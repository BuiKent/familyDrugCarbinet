# Prescription OCR Parsing Algorithm

## Tổng quan

Hệ thống parse đơn thuốc từ ảnh OCR sử dụng thuật toán đa tầng với dictionary song ngữ (Việt/Anh) để trích xuất thông tin chính xác.

## Kiến trúc

```
┌─────────────────────────────────────────────────────────────────┐
│                     ScannerScreen (UI)                          │
│                    ML Kit Text Recognition                      │
└────────────────────────┬────────────────────────────────────────┘
                         │ Raw OCR Text
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                  PrescriptionParser.parse()                     │
│  ┌───────────────┐  ┌──────────────┐  ┌───────────────────────┐ │
│  │ detectLanguage│  │groupIntoBlocks│  │extractMedications    │ │
│  │   (vi/en/mix) │  │              │  │                       │ │
│  └───────────────┘  └──────────────┘  └───────────────────────┘ │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                PrescriptionDictionary                           │
│  ┌──────────────┐  ┌──────────────┐  ┌────────────────────────┐ │
│  │ Field Keywords│  │Drug/Ingredient│  │calculateDrugNameScore│ │
│  │ (300+ terms) │  │ (50+ names)  │  │   (Match scoring)     │ │
│  └──────────────┘  └──────────────┘  └────────────────────────┘ │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                 ParsedDrugEntity (Room DB)                      │
│           Lưu trữ + Học từ dữ liệu scan trước                   │
└─────────────────────────────────────────────────────────────────┘
```

## Thuật toán chi tiết

### 1. Phát hiện ngôn ngữ (`detectLanguage`)

```kotlin
// Đếm từ khóa đặc trưng cho từng ngôn ngữ
viIndicators = ["ngày", "thuốc", "viên", "uống", "bác sĩ", "bệnh nhân", "liều"]
enIndicators = ["tablet", "daily", "doctor", "patient", "take", "capsule", "mg"]

if (viCount > enCount + 2) → "vi"
if (enCount > viCount + 2) → "en"  
if (both > 0)              → "mixed"
else                       → "unknown"
```

### 2. Phân nhóm dòng văn bản (`groupIntoBlocks`)

Mỗi dòng được **phân loại** theo nội dung:

| BlockType | Ví dụ |
|-----------|-------|
| `HEADER` | "BS. Nguyễn Văn A", "Ngày: 11/12/2024" |
| `PATIENT` | "Họ tên: Trần Thị B", "Tuổi: 45" |
| `DIAGNOSIS` | "Chẩn đoán: Viêm họng cấp" |
| `MEDICATION` | "1. Paracetamol 500mg", "- Augmentin 625" |
| `INSTRUCTION` | "Ngày 3 lần, sau ăn" |

**Quy tắc gộp block:**
- Dòng MEDICATION + INSTRUCTION liền nhau → Gộp thành 1 block
- Dòng UNKNOWN không tách block hiện tại
- Thay đổi type → Bắt đầu block mới

### 3. Tính điểm tên thuốc (`calculateDrugNameScore`)

```kotlin
fun calculateDrugNameScore(text: String): Int {
    var score = 0
    
    // Positive signals
    if (chứa_ingredient_đã_biết)    score += 50  // "paracetamol", "amoxicillin"
    if (chứa_brand_đã_biết)         score += 40  // "Panadol", "Augmentin"
    if (chứa_pattern_strength)      score += 20  // "500mg", "625"
    if (chứa_form_keyword)          score += 10  // "viên", "tablet"
    if (độ_dài_hợp_lý_3_50)         score += 10
    if (bắt_đầu_chữ_hoa)            score += 5
    
    // Negative signals
    if (chứa_manufacturer_name)     score -= 20  // "DHG Pharma"
    if (là_noise_pattern)           score -= 100 // "Bảo quản", "Đọc kỹ hướng dẫn"
    
    return score
}
```

**Ngưỡng:** `score > 30` → Có thể là tên thuốc

### 4. Trích xuất thuốc (`extractMedications`)

```
Dòng gốc: "1. Paracetamol 500mg x 20 viên"
                │
                ▼
┌───────────────────────────────────────────────────┐
│  extractDrugName()                                │
│  → Loại bỏ "1.", loại strength → "Paracetamol"   │
├───────────────────────────────────────────────────┤
│  extractStrength()                                │
│  → Regex: \d+(?:[.,]\d+)?\s*(mg|ml|g)            │
│  → "500MG"                                        │
├───────────────────────────────────────────────────┤
│  extractQuantity()                                │
│  → Regex: \d+\s*(viên|gói|ống)                   │
│  → "20 viên"                                      │
└───────────────────────────────────────────────────┘
```

### 5. Liên kết dòng liền kề

**Ví dụ đơn thuốc thực tế:**
```
1. Augmentin 625mg          ← MEDICATION (score=90)
   Ngày 3 lần, uống sau ăn  ← INSTRUCTION (liên kết với dòng trên)
   x 21 viên trong 7 ngày   ← INSTRUCTION (tiếp tục liên kết)
```

**Kết quả parse:**
```kotlin
ParsedMedication(
    name = "Augmentin",
    strength = "625MG",
    activeIngredient = "amoxicillin/clavulanate",  // Từ brandToIngredient map
    dosage = "21 viên",
    frequency = "ngày 3 lần",
    timesPerDay = 3,
    duration = "7 ngày",
    instructions = "sau ăn",
    confidence = 0.85
)
```

## Dictionary (PrescriptionDictionary.kt)

### Field Keywords (300+ terms)

| Category | Từ khóa Tiếng Việt | Từ khóa Tiếng Anh |
|----------|-------------------|-------------------|
| Doctor | bác sĩ, bs., phòng khám, bệnh viện | doctor, dr., clinic, hospital |
| Patient | bệnh nhân, họ tên, tuổi | patient, name, age |
| Date | ngày, ngày khám, ngày kê đơn | date, prescribed, issued |
| Dosage | liều dùng, uống, dùng | dosage, take, use |

### Time Patterns

| Tiếng Việt | Tiếng Anh | Code |
|------------|-----------|------|
| sáng | morning | `morning` |
| trưa | noon | `noon` |
| tối | evening | `evening` |
| trước ăn | before meal | `before_meal` |
| sau ăn | after meal | `after_meal` |

### Frequency Patterns

| Pattern | Số lần/ngày |
|---------|-------------|
| "ngày 1 lần", "once daily", "qd" | 1 |
| "ngày 2 lần", "twice daily", "bid" | 2 |
| "ngày 3 lần", "three times daily", "tid" | 3 |
| "ngày 4 lần", "qid" | 4 |

### Active Ingredients (50+)

```kotlin
val commonIngredients = listOf(
    // Pain/Fever
    "paracetamol", "ibuprofen", "aspirin", "diclofenac",
    // Antibiotics
    "amoxicillin", "azithromycin", "ciprofloxacin", "cephalexin",
    // Stomach
    "omeprazole", "esomeprazole", "pantoprazole",
    // Allergy
    "cetirizine", "loratadine", "fexofenadine",
    // ...và nhiều hơn
)
```

### Brand → Ingredient Mapping

```kotlin
val brandToIngredient = mapOf(
    "panadol" to "paracetamol",
    "advil" to "ibuprofen",
    "augmentin" to "amoxicillin/clavulanate",
    "zithromax" to "azithromycin",
    "nexium" to "esomeprazole",
    "zyrtec" to "cetirizine",
    // ...
)
```

## Noise Filtering

Các pattern bị lọc bỏ (không phải tên thuốc):

```kotlin
val noisePatterns = listOf(
    "bảo quản.*°c",           // Hướng dẫn bảo quản
    "để xa tầm tay trẻ em",   // Cảnh báo
    "đọc kỹ hướng dẫn",       // Thông tin chung
    "thuốc kê đơn|rx only",   // Nhãn đơn thuốc
    "made in|sản xuất tại",   // Nơi sản xuất
    "^\\d{10,}$",             // Barcode
    "^www\\.|http",           // URL
)
```

## Learning Database (ParsedDrugEntity)

```sql
CREATE TABLE parsed_drugs (
    id INTEGER PRIMARY KEY,
    originalName TEXT,       -- Tên gốc từ OCR
    normalizedName TEXT,     -- Tên chuẩn hóa (lowercase)
    activeIngredient TEXT,   -- Dược chất (nếu match)
    strength TEXT,           -- Hàm lượng
    formKey TEXT,            -- Dạng thuốc
    scanCount INTEGER,       -- Số lần quét (tăng dần)
    confirmCount INTEGER,    -- Số lần user xác nhận
    confidenceScore REAL,    -- Điểm tin cậy
    detectedLanguage TEXT,   -- vi/en/mixed
    firstSeenAt TEXT,        -- Thời điểm quét đầu
    lastSeenAt TEXT          -- Thời điểm quét cuối
);
```

**Cách sử dụng:**
1. Khi quét thuốc mới → Lưu vào DB với `scanCount = 1`
2. Nếu đã tồn tại (match `normalizedName`) → Tăng `scanCount`
3. User xác nhận đúng → Tăng `confirmCount`
4. Thuốc có `confirmCount` cao → Ưu tiên trong gợi ý

## Confidence Scoring

```kotlin
fun calculateConfidence(drugLine: String, instructions: List<String>): Float {
    var confidence = 0f
    
    // Dictionary score (0-0.5)
    val dictScore = calculateDrugNameScore(drugLine)
    confidence += (dictScore / 100f).coerceIn(0f, 0.5f)
    
    // Has instructions (+0.2)
    if (instructions.isNotEmpty()) confidence += 0.2f
    
    // Has strength (+0.15)
    if (extractStrength(drugLine) != null) confidence += 0.15f
    
    // Has form (+0.15)
    if (extractForm(drugLine) != null) confidence += 0.15f
    
    return confidence.coerceIn(0f, 1f)
}
```

## Ví dụ thực tế

### Input (OCR text):
```
PHÒNG KHÁM ĐA KHOA ABC
BS. Nguyễn Văn Minh
Ngày: 11/12/2024

Bệnh nhân: Trần Thị Lan
Tuổi: 35

Chẩn đoán: Viêm họng cấp

RP:
1. Augmentin 625mg
   Ngày 3 lần x 7 ngày, uống sau ăn
   Số lượng: 21 viên

2. Paracetamol 500mg  
   Uống khi sốt, cách 6 tiếng
   Số lượng: 10 viên
```

### Output (ParsedPrescription):
```kotlin
ParsedPrescription(
    doctorName = "Nguyễn Văn Minh",
    clinicName = "PHÒNG KHÁM ĐA KHOA ABC",
    patientName = "Trần Thị Lan",
    prescriptionDate = "11/12/2024",
    diagnosis = "Viêm họng cấp",
    detectedLanguage = "vi",
    medications = [
        ParsedMedication(
            name = "Augmentin",
            strength = "625MG",
            activeIngredient = "amoxicillin/clavulanate",
            frequency = "ngày 3 lần",
            timesPerDay = 3,
            duration = "7 ngày",
            instructions = "sau ăn",
            quantity = "21 viên",
            confidence = 0.85
        ),
        ParsedMedication(
            name = "Paracetamol",
            strength = "500MG",
            activeIngredient = "paracetamol",
            instructions = "khi sốt, cách 6 tiếng",
            quantity = "10 viên",
            confidence = 0.92
        )
    ]
)
```

## Files

| File | Mô tả |
|------|-------|
| `PrescriptionDictionary.kt` | Dictionary song ngữ với 300+ terms |
| `PrescriptionParser.kt` | Parser chính với block grouping |
| `ParsedDrugEntity.kt` | Room entity cho learning DB |
| `ParsedDrugDao.kt` | DAO với upsert, search queries |

## Cải tiến tương lai

1. **Machine Learning**: Train model nhận diện block/field thay vì regex
2. **Fuzzy Matching**: Dùng Levenshtein distance cho OCR errors
3. **Auto-complete**: Gợi ý tên thuốc từ learning DB
4. **Cloud Sync**: Đồng bộ learning DB giữa users (ẩn danh)
