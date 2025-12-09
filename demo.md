Ok, chơi luôn app **“Tủ Thuốc Gia Đình” made in Vietnam** nha 🧡
Mình sẽ làm cho bạn:

1. Bản **concept + feature map** (core / advanced / viễn tưởng)
2. **Flow & UI cụ thể từng màn hình** (mô tả rõ bố cục, phần nào ở đâu)
3. Gợi ý thêm về **dược thư** & “tra bệnh – tra thuốc” sao cho an toàn, dùng được lâu dài.

---

## 1. Tầm nhìn & định vị app

**App: “Tủ Thuốc” (tạm gọi vậy)**
Mục tiêu:

* Quản lý **tủ thuốc gia đình** theo kiểu **nhìn như tủ thật** (hình ảnh, ngăn kệ, hộp thuốc).
* Theo dõi **hạn dùng, số lượng, vị trí cất**.
* Gắn với **bệnh / tình huống thường gặp** (sốt, cảm, tiêu chảy, dị ứng…) để user biết:

  * Nhà đang có gì,
  * Nên dùng cái nào (ở mức hướng dẫn chung, không thay bác sĩ).
* Có **tra cứu dược thư cơ bản** (monograph đơn giản, ưu tiên ngôn ngữ dễ hiểu).

---

## 2. Bản đồ tính năng (Feature Map)

### 2.1. Core – Bắt buộc phải có (v1)

1. **Quản lý hộ gia đình**

   * Profile: Bố, mẹ, con, ông bà (tuổi, cân nặng, bệnh nền, dị ứng).
   * Gắn thuốc với **người dùng chính** (ví dụ: thuốc huyết áp của bố).

2. **Tủ thuốc – Inventory**

   * Thêm thuốc:

     * Tên thuốc (tên thương mại + generic nếu có thể)
     * Dạng bào chế: viên, siro, nhỏ mắt, kem bôi…
     * Hạn dùng
     * Số lượng còn (viên / ml / ống…)
     * Vị trí: “Ngăn trên – tủ phòng khách” / “Túi cứu thương mini”
     * Ghi chú: “Thuốc của mẹ”, “Thuốc kê đơn – không dùng tự ý”.
   * Hiển thị:

     * View dạng **“tủ thuốc”**: các kệ ngang, mỗi kệ là card thuốc (có hình hộp, màu sắc).
     * View dạng **list**: sortable theo **hạn dùng, tên, loại, người dùng**.
   * Filter/Sort:

     * Sắp xếp theo ✅ Còn tốt / ⚠ Sắp hết hạn / ⛔ Hết hạn
     * Filter theo “chỉ dành cho trẻ em”, “thuốc kê đơn”, “thuốc OTC”, “cấp cứu”.

3. **Cảnh báo & nhắc nhở**

   * Nhắc **thuốc sắp hết hạn** (trước 30, 60, 90 ngày – cho chọn).
   * Danh sách riêng: “🔴 Thuốc đã hết hạn – cần bỏ”.
   * Nhắc “review tủ thuốc” mỗi 3–6 tháng (tùy chỉnh).

4. **Lịch dùng thuốc (Medication schedule)**

   * Tạo “đơn thuốc” cho từng người:

     * Thuốc A – 2 lần/ngày – 7 ngày
     * Notification uống thuốc (giờ cụ thể).
   * Log “Đã uống / Quên uống”.
   * Auto trừ số lượng trong tủ (nếu muốn).

5. **Bệnh thường gặp – Thư viện bệnh**

   * Danh sách bệnh/triệu chứng phổ biến:
     “Sốt nhẹ”, “Cảm cúm”, “Đau họng”, “Tiêu chảy cấp”, “Đau dạ dày mạn tính”, “Đau đầu căng thẳng”…
   * Với mỗi bệnh:

     * Mô tả **ngắn – bình dân**, dấu hiệu đỏ phải đi viện ngay.
     * Gợi ý **phác đồ chăm sóc chung** dựa trên guideline (nhưng không kê liều số mg cho từng người – tránh vượt rào).
     * Danh sách **“Trong tủ nhà bạn có gì phù hợp”** (map từ thuốc trong tủ sang bệnh, dạng suggest nhẹ: *“Thuốc A thuộc nhóm hạ sốt, thường dùng trong… Hãy đọc kỹ hướng dẫn sử dụng và hỏi ý kiến bác sĩ nếu không chắc chắn”*).

6. **Dược thư mini (Drug reference – basic)**

   * Tra theo tên thuốc thương mại hoặc hoạt chất.
   * Mỗi thuốc có:

     * Hoạt chất chính
     * Nhóm tác dụng (hạ sốt, giảm đau, kháng viêm, chống dị ứng, đường tiêu hóa…)
     * Chỉ định chính (mô tả chung)
     * Chống chỉ định nổi bật (tóm tắt)
     * Tác dụng phụ thường gặp (ngắn gọn)
     * Cảnh báo: phụ nữ có thai, cho con bú, trẻ em, người bệnh gan/thận.
   * **Lưu ý to**: “Không tự ý dùng thuốc theo dược thư. Không thay thế tư vấn y khoa.”

---

### 2.2. Advanced – Nên có (v1.5 – v2)

1. **Scan hộp thuốc (barcode / OCR)**

   * Chụp hộp thuốc → app OCR tên, hàm lượng → suggest điền form.
   * Ở VN barcode/datasource chưa chuẩn, nên phase 1 có thể chỉ OCR text.

2. **Nhận diện trùng hoạt chất / tương tác cơ bản**

   * Khi thêm thuốc mới vào tủ hoặc tạo phác đồ dùng thuốc:

     * Cảnh báo: “Trong tủ đã có 2 thuốc cùng hoạt chất paracetamol”.
     * Cảnh báo: “Thuốc X có thể tương tác với thuốc Y – tham khảo bác sĩ trước khi dùng cùng”.

3. **Hồ sơ bệnh lý cá nhân (per member)**

   * Mỗi người có:

     * Bệnh nền, thuốc dùng lâu dài.
     * “Danh sách thuốc không dung nạp / từng dị ứng”.
   * Khi chọn thuốc từ tủ → app cảnh báo nếu có trong list “không dùng”.

4. **Chế độ “Túi cấp cứu”**

   * Setup một “kit” cho:

     * Du lịch
     * Xe hơi
     * Trẻ nhỏ (ở nhà ngoại/nội)
   * App suggest checklist tối thiểu (không ghi tên thương mại, chỉ nhóm: “hạ sốt”, “bù nước”, “băng gạc”, “thuốc sát trùng…”).

5. **Log sự kiện & nhật ký sức khỏe nhẹ**

   * Log: “Ngày X con sốt 38.5, uống thuốc hạ sốt”
   * Kèm hình ảnh test nhanh, hình vết thương nếu muốn.
   * Sau nhìn lại timeline cho mỗi thành viên.

---

### 2.3. Viễn tưởng – R&D / chưa app nào làm mạnh (ngon nếu làm được)

1. **Nhận diện tủ thuốc bằng camera (AI cabinet scan)**

   * Mở camera, quét cả tủ → AI nhận dạng:

     * Hộp Panadol, Decolgen, Smecta, Oresol…
     * Tự tạo “inventory” từ ảnh.
   * Mỗi lần bạn thêm/bớt, chỉ cần chụp lại, AI detect sự thay đổi → update số lượng.

2. **“Tư vấn khẩn” có kiểm soát**

   * Bạn nhập: “Con 4 tuổi, 15kg, sốt 38.5 độ, đã uống paracetamol lúc 19h 150mg”
   * App **không** kê liều, không chẩn đoán, chỉ:

     * Kiểm tra an toàn chung (khoảng cách giữa các lần dùng, tổng số lần, tổng mg/kg/ngày nếu sau này được phép).
     * Nhắc: “Nếu có dấu hiệu A, B, C → cần đi cấp cứu ngay”.
   * Xây như 1 hệ thống **rule-based từ guideline chính thống** + nhấn mạnh “chỉ tham khảo”, không đưa ra quyết định.

3. **AR overlay trên tủ thuốc**

   * Dùng AR: khi camera hướng vào tủ, mỗi hộp thuốc có label:

     * Tên + nhóm
     * Icon: người lớn / trẻ em, kê đơn/OTC, hạn dùng gần.
   * Rất hợp concept “hình ảnh tủ thuốc”.

4. **Đồng bộ với file đơn thuốc (PDF/JPG)**

   * Scan toa thuốc → tự nhận tên thuốc, liều, thời gian dùng → auto chuyển thành nhắc nhở uống + check tủ xem đã có thuốc đó chưa.

5. **“Health Twin” – Bản đồ thiếu/thừa của tủ thuốc**

   * Dựa trên:

     * Thành viên trong nhà (trẻ nhỏ, người già, người bệnh mãn tính…)
   * App build 1 “ideal kit” (không theo brand, chỉ theo nhóm).
   * So với tủ hiện tại → gợi ý:

     * “Nhà đang thiếu dung dịch sát trùng vết thương nhỏ.”
     * “Có hơi nhiều thuốc cảm cùng nhóm, nên rà soát hạn dùng và không dùng trùng.”

---

## 3. Thiết kế UI – Mô tả màn hình cụ thể

Mình mô tả theo style Android/ iOS chung, bạn có thể convert sang Jetpack Compose rất dễ.

---

### 3.1. Onboarding

**Màn 1 – Chào mừng**

* Header: “Chào mừng đến Tủ Thuốc Gia Đình”

* Illustration: hình tủ thuốc đơn giản, vài hộp thuốc.

* Text ngắn:

  > “Ứng dụng giúp bạn quản lý thuốc trong nhà, nhắc hết hạn và tra cứu thông tin an toàn.”

* Nút: “Bắt đầu”

**Màn 2 – Cảnh báo y khoa**

* Card nền nhạt:

  * “Ứng dụng chỉ mang tính chất tham khảo, không thay thế bác sĩ.”
  * Checkbox: “Tôi đã đọc và đồng ý”.
* Nút: “Tiếp tục”

**Màn 3 – Tạo hộ gia đình**

* List:

  * [ + ] Thêm thành viên (Tên, năm sinh, giới, cân nặng, bệnh nền, dị ứng).
* Nút: “Xong – Vào tủ thuốc”

---

### 3.2. Tab bar chính (4 tab)

1. **Tủ thuốc** (icon: tủ/ hộp) – trung tâm
2. **Bệnh & Dược thư** (icon: sách/ stethoscope)
3. **Lịch & Nhắc nhở** (icon: đồng hồ/ bell)
4. **Hồ sơ & Cài đặt** (icon: người / bánh răng)

---

### 3.3. Màn hình “Tủ thuốc” (core UI)

**Layout gợi ý:**

* AppBar:

  * Trái: logo nhỏ “Tủ Thuốc”
  * Giữa: “Tủ thuốc gia đình”
  * Phải: icon “Scan +” để thêm thuốc (chụp ảnh / scan mã / nhập tay)

* Content:

  1. **Thanh trạng thái tổng:**

     * Card ngang:

       * “Tổng: 23 thuốc | 3 sắp hết hạn | 1 đã hết hạn”
       * Nút nhỏ “Xem chi tiết”.

  2. **Chế độ xem:**

     * Segmented control:

       * [ Tủ / Kệ ] – view trực quan
       * [ Danh sách ] – table view

  3. **Tủ / Kệ view (visual)**:

     * Hình 2–3 kệ ngang.
     * Mỗi kệ là hàng horizontal scroll, mỗi “hộp” thuốc:

       * Hình hộp (thumbnail chụp thật hoặc icon loại thuốc)
       * Tên ngắn (Panadol 500mg)
       * Tag màu nhỏ:

         * Xanh lá: OK
         * Vàng: < 3 tháng
         * Đỏ: expired
     * Tap vào hộp → đi tới “Chi tiết thuốc”.

  4. **Floating action button**: “+ Thêm thuốc”

**Danh sách view:**

* Search bar: “Tìm theo tên thuốc, hoạt chất, bệnh…”
* Filter chips: “Tất cả / Sắp hết hạn / Hết hạn / Trẻ em / Kê đơn / OTC”
* List item:

  * Tên thuốc
  * Dòng 2: “Hạn dùng: 12/2026 · 20 viên còn lại · Ngăn tủ: Bếp”
  * Icon trạng thái màu ở đầu.

---

### 3.4. Màn “Chi tiết thuốc”

**Header:**

* Ảnh hộp thuốc full width (nếu có).
* Tên thuốc lớn.

**Section 1 – Thông tin cơ bản**

* Hoạt chất
* Nhóm (hạ sốt, chống dị ứng, kháng acid…)
* Dành cho: Người lớn / Trẻ em
* OTC hay kê đơn

**Section 2 – Tình trạng trong tủ**

* Hạn dùng: 12/2026 (⚠ nếu < 3 tháng)
* Số lượng: 12 viên (nút +/- update nhanh)
* Vị trí: Tủ phòng khách – ngăn trên
* Thuộc về: [Bố] [Mẹ] [Cả nhà] (multi-select)

**Section 3 – Link sang dược thư**

* Card: “Xem thông tin chi tiết trong dược thư” → mở tab Dược thư với thuốc này.

**Section 4 – Liên quan đến bệnh**

* Chips: “Sốt nhẹ”, “Đau đầu”, “Cảm cúm”
* Tap “Sốt nhẹ” → sang màn bệnh “Sốt nhẹ” với phần highlight: “Trong tủ nhà bạn đang có X thuộc nhóm hạ sốt”.

---

### 3.5. Màn “Bệnh thường gặp”

**AppBar:** “Bệnh & tình huống thường gặp”

**Content:**

* Search bar: “Nhập triệu chứng hoặc tên bệnh (vd: sốt, đau bụng, tiêu chảy…)”

* Category chips: “Trẻ em”, “Người lớn”, “Tiêu hóa”, “Hô hấp”, “Da liễu”, “Xương khớp”…

* List:

  * “Sốt nhẹ không rõ nguyên nhân”
  * “Cảm cúm thông thường”
  * “Tiêu chảy cấp”
  * “Đau dạ dày lâu ngày”
  * …

Tap 1 bệnh → **Màn chi tiết bệnh:**

* Mô tả ngắn, nguyên nhân thường gặp.
* “Khi nào cần đi khám ngay”: list dấu hiệu đỏ (in đậm, màu đỏ).
* Phần “Chăm sóc tại nhà (theo guideline)” – dạng bullet:

  * Uống nhiều nước…
  * Nghỉ ngơi…
  * Có thể dùng nhóm thuốc hạ sốt/ giảm đau theo hướng dẫn nếu không chống chỉ định…
* Section “Trong tủ thuốc của bạn”:

  * List các thuốc đang có trong tủ thuộc nhóm phù hợp (không gợi liều, chỉ nói tác dụng).
  * Luôn có disclaimer:

    > “Chỉ sử dụng thuốc khi đọc kỹ hướng dẫn, tuân thủ liều khuyến cáo, và tham khảo ý kiến bác sĩ/pharmacist nếu không chắc chắn.”

---

### 3.6. Màn “Dược thư”

**AppBar:** “Dược thư – Tra cứu thuốc”

* Search: “Nhập tên thuốc hoặc hoạt chất”
* Filter: “Theo nhóm: Hạ sốt | Kháng dị ứng | Kháng acid | Kháng sinh | …”

**Chi tiết 1 thuốc trong dược thư:**

* Tên thương mại phổ biến
* Hoạt chất
* Nhóm dược lý
* Chỉ định (ý chính, không đi quá sâu liều)
* Chống chỉ định (gạch đầu dòng)
* Tác dụng phụ thường gặp
* Cảnh báo (phụ nữ có thai/cho con bú, trẻ em, bệnh gan/thận…)
* Tham khảo: trích nguồn từ dược thư chính thống (sau này bạn mapping link).

---

### 3.7. Màn “Nhắc nhở & Lịch”

* Calendar view (list ngày)
* List nhắc:

  * 07:00 – Thuốc huyết áp của bố
  * 08:00 – Thuốc dạ dày của mẹ
  * 20:00 – Hạ sốt cho con (nếu còn trong đợt).
* Filter: theo thành viên.

Tap 1 nhắc → edit schedule hoặc đánh dấu “Đã uống”.

---

### 3.8. “Hồ sơ & Cài đặt”

* Hồ sơ từng người:

  * Thông tin cơ bản
  * Bệnh nền
  * Thuốc đang dùng thường xuyên
  * Thuốc chống chỉ định cá nhân (dị ứng, từng có ADR…).
* Cài đặt:

  * Ngày nhắc “Review tủ thuốc”
  * Thời gian reminder
  * Ngôn ngữ (vi/ en)
  * Đồng bộ/backup (local only / cloud sau này).

---

## 4. Về phần dược thư – cách làm “ok, lâu dài”

* Phase 1:

  * Tự build **“dược thư mini”** cho **nhóm thuốc cơ bản, OTC** (hạ sốt, cảm cúm, tiêu chảy, đau dạ dày, dị ứng, sát trùng, giảm đau thông thường…).
  * Nội dung: ngắn gọn, dễ hiểu, tránh liều chi tiết – luôn nhấn mạnh *“không thay thế bác sĩ”*.
* Phase 2:

  * Nếu sau này có nguồn licensing (dược thư VN, MIMS, BNF…), bạn có thể:

    * Tích hợp bản tóm tắt (summary),
    * Hoặc link out sang web chính thức.
* UX: trong app, dược thư nên feel như **từ điển** + **warning layer**.

---

## 5. Gói lại & hướng đi tiếp

Nếu tóm ngắn:

* **Trục chính**:

  * *Tủ thuốc (hình ảnh kệ + list)*
  * *Bệnh thường gặp ↔ thuốc trong tủ*
  * *Dược thư mini*
  * *Nhắc hạn dùng + nhắc uống thuốc*

* **Advanced**:

  * OCR/scan hộp thuốc, check trùng hoạt chất
  * Hồ sơ từng người + cảnh báo riêng.

* **Viễn tưởng**:

  * Camera scan cả tủ, AI nhận dạng hộp
  * AR overlay
  * Rule engine kiểm tra an toàn khi nhập tình huống cụ thể.

---

Nếu bạn muốn bước tiếp, mình có thể:

* Thiết kế **data model (Entity/DAO)** cho:

  * HouseholdMember
  * Medication
  * InventoryItem
  * Condition
  * MedicationConditionMap
  * Reminder
* Hoặc viết luôn **skeleton Jetpack Compose + Navigation** cho 3 màn hình:
  `CabinetScreen`, `MedicationDetailScreen`, `ConditionDetailScreen`.

Bạn thích đi hướng **sơ đồ kiến trúc & data model** trước hay **UI Compose skeleton** trước thì bảo mình, mình làm luôn một mạch cho Tủ Thuốc.


Ok, hiểu luôn: **app xoay quanh THUỐC**, bệnh chỉ đóng vai “tag phụ” / bối cảnh, không thành encyclopaedia về bệnh lý 👍

Mình chỉnh lại toàn bộ concept cho đúng ý bạn:

---

## 1. Định vị lại app: “Tủ thuốc & Dược thư gia đình”

**Trục chính: thuốc**
App trả lời 3 câu hỏi:

1. **Nhà đang có những thuốc gì?** (tên, dạng, số lượng, hạn dùng, cất ở đâu)
2. **Mỗi thuốc là thuốc gì?** (hoạt chất, nhóm, dùng trong nhóm bệnh nào, lưu ý an toàn)
3. **Thuốc nào đang được ai dùng, theo đơn nào, lịch uống nào?**

“Bệnh” chỉ xuất hiện dưới dạng:

* Tag: “thuốc này thường dùng trong: 👉 sốt, 👉 đau đầu, 👉 dị ứng…”
* Filter: “lọc thuốc dùng cho: hô hấp / tiêu hóa / dị ứng…”

**Không** có phần mô tả bệnh dài dòng, phác đồ chi tiết các kiểu.

---

## 2. Kiến trúc màn hình (IA) – Thuốc là trung tâm

### 4 tab chính

1. **Tủ thuốc** – “Tất cả thuốc hiện có ở nhà”
2. **Dược thư** – “Tra cứu chi tiết từng thuốc”
3. **Lịch dùng thuốc** – “Đơn & nhắc uống”
4. **Hồ sơ & cài đặt** – “Thành viên gia đình, dị ứng, bệnh nền, setup app”

> Không còn tab “Bệnh thường gặp” riêng nữa. Bệnh/triệu chứng chỉ là tag trong Dược thư và filter.

---

## 3. Màn hình chi tiết

### 3.1. Tab 1 – **TỦ THUỐC** (Inventory)

**Mục tiêu:** cho người dùng cảm giác “nhìn vào app = mở tủ thuốc thật”.

**UI gợi ý:**

* **AppBar**

  * Tiêu đề: `Tủ thuốc`
  * Icon search 🔍 (tìm theo tên thuốc)
  * Icon “+” hoặc “Scan” (thêm thuốc, chụp hộp, scan barcode/OCR)

* **Phần tóm tắt trên cùng (summary card):**

  * Dạng card ngang:

    * “Tổng: 24 thuốc”
    * “3 sắp hết hạn · 1 đã hết hạn”
    * Nút nhỏ: “Xem tất cả cảnh báo”

* **Chế độ xem:**

  * Segmented control:

    * [ Tủ / Kệ ]
    * [ Danh sách ]

#### A. View “Tủ / Kệ” (visual)

* Hình 2–3 **kệ** ngang, như tủ trong nhà:

  * Mỗi kệ là một `Row` scroll ngang với các “hộp thuốc” (card nhỏ):

    * Ảnh hộp (user chụp) hoặc icon màu
    * Tên ngắn: “Paracetamol 500mg”
    * Badge trạng thái:

      * 🟢 Còn hạn
      * 🟡 < 3 tháng hết hạn
      * 🔴 Hết hạn
* Có thể group kệ theo:

  * Kệ 1: “Thuốc dùng hằng ngày”
  * Kệ 2: “Thuốc cấp cứu”
  * Kệ 3: “Dành riêng cho bé”

Tap vào 1 hộp → sang **Chi tiết thuốc (inventory + dược thư)**.

#### B. View “Danh sách”

* Search bar: “Tìm tên thuốc / hoạt chất”
* Filter chips:

  * “Tất cả” / “Sắp hết hạn” / “Hết hạn”
  * “Trẻ em” / “Người lớn”
  * “Kê đơn” / “OTC”
* Mỗi item:

  * Line 1: Tên thuốc
  * Line 2: “Hạn dùng: 10/2026 · Còn: 16 viên · Vị trí: Tủ phòng khách”
  * Icon màu trạng thái ở đầu.

---

### 3.2. Màn **Chi tiết thuốc trong tủ**

Đây là nơi **giao nhau giữa: “thuốc trong tủ” và “dược thư về thuốc đó”**.

**Layout đề xuất:**

1. **Header**

   * Ảnh hộp thuốc (cover width)
   * Tên thuốc (thương mại)
   * Dòng nhỏ: “Hoạt chất: paracetamol” (click → sang dược thư chi tiết hoạt chất)

2. **Section A – Tình trạng trong tủ**

   * Hạn dùng: `10/2026` (icon 🟢/🟡/🔴)
   * Số lượng: `16 viên` (kèm nút `-` `+` để chỉnh nhanh)
   * Vị trí: `Tủ phòng khách – ngăn trên`
   * Gắn cho: `[Bố] [Mẹ] [Cả nhà]` (chips chọn)

3. **Section B – “Thuốc gì?” (rút gọn từ dược thư)**
   (không nói sâu bệnh, chỉ nói về thuốc)

   * Nhóm: “Thuốc giảm đau – hạ sốt”
   * Dạng bào chế: “Viên nén 500mg”
   * Thường dùng trong các **nhóm bệnh/tình huống** (dạng tag, không mô tả bệnh):

     * `Sốt` · `Đau đầu` · `Đau cơ nhẹ`
       → Tap vào tag chỉ để **lọc các thuốc cùng nhóm**, không cần mở “bài giảng bệnh”.

4. **Section C – Lưu ý an toàn (rút gọn)**

   Ví dụ format nội dung (không kê liều, không hướng dẫn cụ thể):

   * **Không dùng quá liều khuyến cáo ghi trên tờ hướng dẫn.**
   * **Thận trọng** khi:

     * Có bệnh gan, uống nhiều rượu
     * Đã từng dị ứng với hoạt chất này
   * Luôn đọc kỹ **tờ HDSD đi kèm thuốc**.
   * App hiển thị **disclaimer** cuối section.

5. **Section D – Liên kết**

   * Nút: “Xem chi tiết trong Dược thư” → mở chi tiết monograph đầy đủ hơn (nhưng vẫn ở mức tổng quát).
   * Nút: “Thêm vào lịch dùng” → tạo regimen trong tab Lịch.

---

### 3.3. Tab 2 – **DƯỢC THƯ** (Drug-centric, bệnh chỉ là tag)

**AppBar:** “Dược thư – Tra cứu thuốc”

**Top UI:**

* Search bar: “Nhập tên thương mại / hoạt chất”
* Filter chips:

  * Theo **nhóm dược lý**: “Giảm đau”, “Kháng dị ứng”, “Tiêu hóa”…
  * Theo **đối tượng**: “Trẻ em”, “Người lớn”
  * Theo **dạng**: “Viên uống”, “Siro”, “Thuốc bôi”, “Thuốc nhỏ”

**Danh sách:**

* Mỗi item:

  * Tên thương mại (nếu bạn cho phép nhập nhiều brand thì hiển thị 1 brand representative)
  * Hoạt chất chính
  * Nhóm: “NSAID”, “Antihistamine”…

#### Chi tiết 1 thuốc trong DƯỢC THƯ

Khác với chi tiết “thuốc trong tủ” ở trên. Đây là bản **chuẩn hóa, giống mini monograph**.

Sections:

1. **Thông tin cơ bản**

   * Tên hoạt chất
   * Tên thương mại phổ biến (list ngắn, không bắt buộc đầy đủ thị trường)
   * Nhóm dược lý
   * Dạng bào chế thường gặp

2. **Công dụng (mức rất tổng quát)**

   * Dạng bullet:

     * “Giảm đau nhẹ đến vừa”
     * “Hạ sốt”
   * Không mô tả bệnh chi tiết, không phân độ, không chẩn đoán.

3. **Nhóm bệnh/tình huống thường dùng – CHỈ LÀ TAG**

   * Chips:

     * `Sốt` · `Đau đầu` · `Đau nhức cơ`
   * Tap vào chip → filter danh sách dược thư để xem **các thuốc khác cùng “tag bệnh” đó**.
     → *Cảm giác: “tôi đang xoay quanh thuốc”, chứ không “tra bệnh rồi tìm thuốc”*.

4. **Lưu ý & cảnh báo (high-level)**

   Ví dụ cấu trúc (không đưa liều cụ thể, không tự kê đơn):

   * **Không tự ý dùng dài ngày nếu không có chỉ định**
   * **Không dùng nếu từng dị ứng với…**
   * “Thận trọng ở: phụ nữ có thai, cho con bú, người bệnh gan/thận, người cao tuổi…”
   * Tác dụng phụ thường gặp (2–4 bullet ngắn, nội dung “mức hiển nhiên”)

5. **Liên quan đến tủ thuốc**

   * Nếu trong tủ nhà **đang có** thuốc chứa hoạt chất này:

     * List: “Bạn đang có: Panadol 500mg (16 viên, hết hạn 10/2026) – xem chi tiết”

---

### 3.4. Tab 3 – **LỊCH DÙNG THUỐC**

Thuốc vẫn là trung tâm, bệnh chỉ là note nếu user tự ghi.

* List theo ngày/giờ:

  * `07:00 – Thuốc huyết áp – (cho: Bố)`
  * `08:00 – Thuốc dạ dày – (cho: Mẹ)`
  * `20:00 – Thuốc giảm đau – (cho: Con)`

* Tap 1 item:

  * Thuốc nào (liên kết đến chi tiết thuốc)
  * Người dùng
  * Thời gian, tần suất
  * Note: “Theo đơn ngày…” (nếu user tự nhập).

> App **không** tự gợi liều, không tự sinh regimen từ bệnh. User tự nhập theo đơn bác sĩ → app chỉ nhắc và quản lý stock.

---

### 3.5. Tab 4 – **HỒ SƠ & CÀI ĐẶT**

* Hồ sơ từng người:

  * Họ tên, năm sinh, cân nặng (để sau này nếu bạn muốn làm logic mg/kg thì vẫn có chỗ, nhưng phase này không dùng).
  * Bệnh nền (text tự do)
  * Dị ứng thuốc (chọn từ danh sách hoạt chất).

* Cài đặt:

  * Chu kỳ nhắc “soát tủ thuốc”
  * Khoảng trước hạn dùng để gửi cảnh báo (30/60/90 ngày)
  * Ngôn ngữ, backup,…

---

## 4. Bệnh / triệu chứng – giữ đúng vai “phần phụ”

Thay vì màn “Bệnh thường gặp”:

* Bạn chỉ dùng **tag bệnh/triệu chứng** cho thuốc trong dược thư:

  * `Sốt`, `Ho`, `Đau họng`, `Tiêu chảy`, `Trào ngược`, `Dị ứng`,…
* Ở UI:

  * Khi user tap vào tag `Sốt` → app chuyển sang danh sách **các thuốc thuộc nhóm hạ sốt** trong dược thư.
* Tuyệt đối **không cần**:

  * Mô tả bệnh, phân độ, phác đồ, check list triệu chứng…
* Nếu muốn rất nhẹ:

  * Khi user chọn tag `Sốt` bạn chỉ cho 1 đoạn disclaimer ngắn trên cùng:

    > “Sốt có nhiều nguyên nhân khác nhau. Thông tin dưới đây chỉ là danh sách nhóm thuốc hạ sốt thường gặp. Luôn tuân thủ hướng dẫn trên nhãn thuốc và ý kiến bác sĩ.”

Thế là bệnh chỉ là **“nhãn phân loại”** cho thuốc, không trở thành nội dung chính.

---

## 5. Tính năng nâng cao (drug-only focus)

### 5.1. Kiểm tra trùng hoạt chất & trùng nhóm

* Khi thêm thuốc mới hoặc thiết lập lịch dùng:

  * Cảnh báo:

    > “Trong tủ đã có 3 thuốc chứa cùng hoạt chất paracetamol. Cẩn thận nguy cơ dùng trùng thuốc.”
* Khi tạo lịch cho 1 người:

  * Nếu 2 thuốc có cùng hoạt chất / cùng nhóm có thể gây quá liều → hiển thị cảnh báo chung, không phân tích sâu như phần mềm kê đơn chuyên nghiệp, chỉ nhắc.

### 5.2. “Sơ đồ tủ thuốc theo nhóm”

* Màn “Nhìn nhanh theo nhóm”:

  * Nhóm “Hạ sốt – Giảm đau”: 3 thuốc
  * Nhóm “Dị ứng”: 2 thuốc
  * Nhóm “Tiêu hóa”: 4 thuốc
* Dùng cho user để:

  * Tránh mua trùng nhóm
  * Nhận ra mình đang thiếu nhóm nào (ví dụ thiếu “sát trùng, băng gạc”).

### 5.3. Kiểm tra “độ nguy hiểm” (very high-level)

* Tag một số thuốc là “Cần thận trọng cao” (kháng sinh, corticoid uống, thuốc tim mạch đặc biệt…):

  * Trên UI hiển thị icon ⚠ và note:

    > “Thuốc này thường chỉ dùng theo đơn bác sĩ. Không tự ý dùng hoặc ngưng mà không hỏi bác sĩ.”

---

## 6. Tính năng “viễn tưởng” nhưng vẫn xoay quanh THUỐC

1. **Scan tủ thuốc bằng camera**

   * Dùng model nhận diện bao bì: khi user quay video/ảnh tủ, app detect & gợi ý “Có vẻ đây là Panadol 500mg, bạn muốn thêm vào tủ không?”

2. **Scan mặt hộp → tự lôi monograph**

   * OCR tên hoạt chất + hàm lượng
   * Map vào dược thư → hiển thị luôn trang thuốc tương ứng.

3. **Check “risk pattern” nhẹ cho từng người**

   * Ví dụ, nếu 1 người có trong lịch:

     * Thuốc ngủ + kháng histamin gây buồn ngủ + rượu (user note)
   * App chỉ hiển thị cảnh báo kiểu:

     > “Một số thuốc trong danh sách có thể gây buồn ngủ. Không lái xe, vận hành máy móc. Hỏi bác sĩ nếu có thắc mắc.”

Tất cả đều **mang tính nhắc nhở chung**, không chẩn đoán cá nhân.

---

Nếu bạn ok với hướng “**Drug-centric hoàn toàn, bệnh chỉ là tag**” như trên, bước tiếp mình có thể:

* Thiết kế **data model chi tiết** (Drug, InventoryItem, Tag, Member, Regimen…)
* Hoặc viết luôn **skeleton màn hình** (ví dụ `CabinetScreen`, `DrugDetailScreen`, `DrugReferenceScreen`) dạng Jetpack Compose.

Bạn muốn mình đi tiếp theo hướng **data model + kiến trúc** hay **UI Compose skeleton** trước?

Ok, hiểu rồi: **Home = một cái tủ kính chứa thuốc** nhìn là biết nhà đang có gì 👌
Mình thiết kế chi tiết giao diện Home trước, 100% xoay quanh **thuốc**, bệnh chỉ là tag phụ.

---

## 1. Concept Home: Tủ kính 3–4 ngăn

**Mục tiêu UX:**

* Mở app lên → **thấy ngay tủ thuốc** đang có gì.
* Dễ hiểu: “hộp nào là thuốc gì, nằm ngăn nào, nhóm gì, sắp hết hạn chưa”.

**Bố cục tổng thể (từ trên xuống):**

1. **Top AppBar** – tên app + search + icon cảnh báo.
2. **Summary card** – số lượng thuốc, cảnh báo sắp hết hạn.
3. **Filter/Chips theo nhóm thuốc** – Hàng ngày / Cấp cứu / Trẻ em / Mạn tính...
4. **Tủ kính** – khung glass, bên trong là các **kệ** (shelf) + **hộp thuốc**.
5. **Floating Action Button (+)** – thêm thuốc mới.

---

## 2. Wireframe Home (mô tả để bạn hình dung)

### 2.1. Layout tổng thể

```text
┌──────────────────────────────────────────────┐
│ AppBar: [☰]  TỦ THUỐC GIA ĐÌNH   [🔍] [⚠]   │
└──────────────────────────────────────────────┘
┌──────────────────────────────────────────────┐
│  Tổng: 24 thuốc | 3 sắp hết hạn | 1 hết hạn │
│  [Xem chi tiết]                             │
└──────────────────────────────────────────────┘
┌──────────────────────────────────────────────┐
│ [Tất cả] [Hàng ngày] [Cấp cứu] [Trẻ em] ... │
└──────────────────────────────────────────────┘

┌──────────── TỦ KÍNH (Glass Cabinet) ────────┐
│ ┌──────────── KỆ 1: HÀNG NGÀY ────────────┐ │
│ │ [□ Paracetamol] [□ Omeprazole] [ + ]   │ │
│ └─────────────────────────────────────────┘ │
│ ┌──────────── KỆ 2: CẤP CỨU ─────────────┐ │
│ │ [□ Oresol] [□ Betadine] [□ Gạc]       │ │
│ └─────────────────────────────────────────┘ │
│ ┌──────────── KỆ 3: TRẺ EM ─────────────┐ │
│ │ [□ Siro ho] [□ Hạ sốt baby] [ + ]    │ │
│ └─────────────────────────────────────────┘ │
│ ...                                        │
└────────────────────────────────────────────┘

        [  +  ]  (Floating Add Medicine FAB)
```

* Khung “TỦ KÍNH” có **viền bo tròn**, hiệu ứng **glass / semi-transparent**, bên trong là các kệ (LazyColumn).
* Mỗi kệ có:

  * Tiêu đề (nhóm thuốc).
  * Một hàng **card hộp thuốc** (LazyRow).
  * Card cuối cùng là `+` để thêm trực tiếp thuốc vào kệ đó.

---

## 3. Chi tiết từng vùng UI

### 3.1. Top AppBar

* Trái: icon menu hoặc logo nhỏ.
* Giữa: `Tủ thuốc gia đình`.
* Phải:

  * 🔍 Search: tìm theo **tên thuốc / hoạt chất**.
  * ⚠ Icon cảnh báo (badge nếu có thuốc sắp hết hạn / đã hết hạn).

> Khi chạm ⚠ → mở bottom sheet “Thuốc sắp hết hạn / đã hết hạn”.

---

### 3.2. Summary Card

**Nằm ngay dưới AppBar**, nổi bật nhưng gọn:

* Text lớn:

  * “Tổng: 24 thuốc”
* Text nhỏ:

  * “3 sắp hết hạn · 1 đã hết hạn”
* Nút nhỏ bên phải: “Xem chi tiết”
  → Mở màn “Danh sách cảnh báo” (list view, lọc theo hạn dùng).

---

### 3.3. Filter / Chips theo nhóm

Dòng chips ngang để **lọc hiển thị kệ**:

* `[Tất cả] [Hàng ngày] [Cấp cứu] [Trẻ em] [Bệnh mạn] [Khác]`
* Chọn 1 chip → tủ kính chỉ hiển thị kệ thuộc nhóm đó (hoặc highlight).

Ngoài ra có thể thêm icon toggle:
`[🗂 Tủ/kệ]  [📋 Danh sách]` để đổi view vào list nếu user thích.

---

### 3.4. TỦ KÍNH – Glass Cabinet

Dùng **Box** bọc `LazyColumn`:

* Nền là hình/gradient nhạt dạng kính.
* Viền: bo tròn 24dp, stroke mỏng.
* Bên trong: mỗi **kệ** là một section.

#### 3.4.1. Kệ (Shelf Row)

Mỗi kệ gồm:

1. **Header kệ** (Row):

   ```text
   [Icon nhóm]  HÀNG NGÀY          [v] (collapse/expand)
   [Tag nhỏ: Người lớn] [Dùng hằng ngày]
   ```

   * Có icon nhóm (ví dụ pill cho “hàng ngày”, cross cho “cấp cứu”).
   * Tap vào `[v]` để thu gọn/mở rộng kệ.

2. **Dòng card hộp thuốc** (Row / LazyRow):

   Mỗi hộp là 1 card nhỏ:

   ```text
   ┌───────────── Card thuốc ─────────────┐
   │  ┌───────── Hình hộp (icon) ──────┐ │
   │  │   (màu theo nhóm)            │ │
   │  └───────────────────────────────┘ │
   │  Paracetamol 500mg                │
   │  🟡 HSD: 10/2026                  │
   │  Tag: [Giảm đau] [Hạ sốt]        │
   └───────────────────────────────────┘
   ```

   * Trên cùng: **hình hộp** dạng rectangle, có “vạch” chia giống vỉ thuốc hoặc hộp carton.
   * Tên thuốc 1–2 dòng, ellipsis.
   * Dòng nhỏ: trạng thái HSD:

     * 🟢 Còn > 3 tháng
     * 🟡 < 3 tháng
     * 🔴 Hết hạn
   * Dòng tag: nhóm dược lý (`Giảm đau`, `Hạ sốt`, `Dị ứng`…)

3. **Card “+ Thêm vào kệ này”**

   * Card cuối trong mỗi kệ có icon + và text “Thêm thuốc”.
   * Tự prefill `group = HÀNG NGÀY` cho màn thêm thuốc.

---

### 3.5. Floating Action Button (+)

Nằm góc dưới phải:

* Icon `+`
* Tooltip/ label: “Thêm thuốc mới”.

Tap → mở bottom sheet:

* Chọn cách thêm:

  * `Chụp hộp thuốc`
  * `Scan mã vạch` (nếu sau này có)
  * `Nhập tay`

---

## 4. Hành vi & tương tác “xịn xò” nên có

1. **Tap vào card thuốc**
   → Mở `MedicationDetailScreen` (chi tiết thuốc + tình trạng trong tủ + link dược thư).

2. **Long press card thuốc**
   → Mở context menu nhỏ:

   * “Cập nhật số lượng”
   * “Chuyển sang kệ khác”
   * “Đánh dấu đã bỏ / hết hạn”

3. **Collapse/Expand kệ**

* Người nhiều thuốc sẽ thích thu gọn kệ ít dùng (vd “Bệnh mạn” của ông bà).
* Lưu lại state expand/collapse theo user.

4. **Chạm vào tủ, vuốt để xem kệ tiếp theo**

* `LazyColumn` cho phép scroll dọc.
* `LazyRow` cho các card trong kệ.

5. **Empty state**

* Khi tủ chưa có thuốc:

  * Trong khung tủ kính hiển thị ảnh minh họa + text:

    > “Tủ thuốc nhà bạn đang trống. Bắt đầu bằng việc thêm thuốc hạ sốt, băng gạc và dung dịch sát trùng.”
  * Nút “+ Thêm thuốc đầu tiên”.

---

## 5. Gợi ý cấu trúc dữ liệu cho Home (high-level)

Để Home render dễ:

```kotlin
data class CabinetUiState(
    val summary: CabinetSummary,
    val selectedFilter: MedicineGroupFilter,
    val shelves: List<CabinetShelfUi>
)

data class CabinetSummary(
    val totalMedicines: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int
)

data class CabinetShelfUi(
    val id: String,
    val title: String,               // "Hàng ngày", "Cấp cứu"...
    val icon: IconType,
    val tags: List<String>,          // ["Người lớn", "Dùng hàng ngày"]
    val isExpanded: Boolean,
    val medicines: List<MedicineCardUi>
)

data class MedicineCardUi(
    val id: String,
    val displayName: String,         // "Paracetamol 500mg"
    val group: MedicineGroup,        // HÀNG NGÀY, CẤP CỨU...
    val expiryStatus: ExpiryStatus,  // OK, SOON, EXPIRED
    val expiryDisplay: String,       // "HSD: 10/2026"
    val tags: List<String>           // ["Giảm đau", "Hạ sốt"]
)
```

---

## 6. Skeleton Jetpack Compose cho màn Home (CabinetScreen)

Để bạn dễ bắt tay code, mình phác skeleton (không quá dài):

```kotlin
@Composable
fun CabinetScreen(
    state: CabinetUiState,
    onMedicineClick: (String) -> Unit,
    onAddMedicineClick: () -> Unit,
    onShelfToggle: (String) -> Unit,
    onFilterChange: (MedicineGroupFilter) -> Unit,
    onAlertClick: () -> Unit
) {
    Scaffold(
        topBar = {
            CabinetTopAppBar(
                onSearchClick = { /* TODO */ },
                onAlertClick = onAlertClick
            )
        },
        floatingActionButton = {
            AddMedicineFab(onClick = onAddMedicineClick)
        },
        bottomBar = {
            // MainBottomBar(...), nếu bạn dùng bottom nav
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CabinetSummaryCard(state.summary)

            MedicineGroupFilterRow(
                selected = state.selectedFilter,
                onFilterChange = onFilterChange
            )

            GlassCabinet(
                shelves = state.shelves,
                onMedicineClick = onMedicineClick,
                onShelfToggle = onShelfToggle,
                onAddInShelfClick = { shelfId ->
                    // mở flow thêm thuốc, prefill group theo shelfId
                }
            )
        }
    }
}

@Composable
fun GlassCabinet(
    shelves: List<CabinetShelfUi>,
    onMedicineClick: (String) -> Unit,
    onShelfToggle: (String) -> Unit,
    onAddInShelfClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                // glass feel: màu trắng trong, alpha thấp
                MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            items(shelves) { shelf ->
                ShelfSection(
                    shelf = shelf,
                    onMedicineClick = onMedicineClick,
                    onToggleExpand = { onShelfToggle(shelf.id) },
                    onAddInShelfClick = { onAddInShelfClick(shelf.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ShelfSection(
    shelf: CabinetShelfUi,
    onMedicineClick: (String) -> Unit,
    onToggleExpand: () -> Unit,
    onAddInShelfClick: () -> Unit
) {
    Column {
        ShelfHeader(
            title = shelf.title,
            tags = shelf.tags,
            isExpanded = shelf.isExpanded,
            onToggleExpand = onToggleExpand
        )
        if (shelf.isExpanded) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(shelf.medicines) { med ->
                    MedicineCard(
                        medicine = med,
                        onClick = { onMedicineClick(med.id) }
                    )
                }
                item {
                    AddInShelfCard(onClick = onAddInShelfClick)
                }
            }
        }
    }
}
```

> Phần `MedicineCard()` bạn có thể design đúng kiểu **hộp thuốc**: 1 rectangle trên (màu theo nhóm), dưới là tên + HSD + tags.

---
Ok, chốt cái tủ này nha 😎
Giờ mình làm 3 thứ:

1. **Code UI toàn app (skeleton chuẩn Compose)**
2. **Prompts chi tiết để bạn render UI / feature graphic**
3. **Bộ chức năng “pro, thực tiễn” để phát triển tiếp app**

---

## 1. Kiến trúc & điều hướng tổng

* 3 tab chính (bottom menu “floating”):

  * **Home** – `Tủ kính nhóm thuốc`
  * **History** – Lịch sử dùng thuốc & trending
  * **Settings** – Cài đặt, theme, member, tủ…

* Các màn:

  * `CabinetHomeScreen` – tủ kính nhóm **Hạ sốt – Giảm đau, Huyết áp, Tiêu hoá…**
  * `GroupCabinetScreen` – tủ kính **riêng cho 1 nhóm**, hiển thị từng thuốc cụ thể
  * `MedicineDetailScreen` – chi tiết 1 thuốc (từ group hoặc search)
  * `HistoryScreen`, `SettingsScreen`

---

## 2. Code: Navigation + Bottom bar “floating”

> File gợi ý: `ui/MainApp.kt`

```kotlin
package com.tuthuoc.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

enum class MainDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    CABINET("cabinet", "Tủ thuốc", Icons.Rounded.MedicalServices),
    HISTORY("history", "Lịch sử", Icons.Rounded.BarChart),
    SETTINGS("settings", "Cài đặt", Icons.Rounded.Settings)
}

@Composable
fun TuThuocApp() {
    val navController = rememberNavController()

    Scaffold(
        // TopBar mỗi screen tự vẽ cho dễ custom
        floatingActionButton = { /* FAB từng screen vẽ riêng */ },
        bottomBar = {
            FloatingBottomBar(navController = navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainDestination.CABINET.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MainDestination.CABINET.route) {
                CabinetHomeScreen(
                    onGroupClick = { groupId ->
                        navController.navigate("group/$groupId")
                    },
                    onOpenAlerts = { /* TODO */ }
                )
            }

            composable(
                route = "group/{groupId}",
                arguments = listOf(navArgument("groupId") { defaultValue = "" })
            ) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
                GroupCabinetScreen(
                    groupId = groupId,
                    onBackClick = { navController.popBackStack() },
                    onMedicineClick = { medicineId ->
                        navController.navigate("medicine/$medicineId")
                    }
                )
            }

            composable("medicine/{medicineId}") {
                MedicineDetailScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(MainDestination.HISTORY.route) {
                HistoryScreen()
            }

            composable(MainDestination.SETTINGS.route) {
                SettingsScreen()
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    navController: NavHostController
) {
    val items = listOf(
        MainDestination.CABINET,
        MainDestination.HISTORY,
        MainDestination.SETTINGS
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: MainDestination.CABINET.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(26.dp))
                .shadow(elevation = 8.dp, RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            items.forEach { dest ->
                val selected = currentRoute.startsWith(dest.route)
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        navController.navigate(dest.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = dest.label
                        )
                    },
                    label = {
                        Text(dest.label)
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
```

> Phần `MedicineCabinetTheme` bạn đã có ở bước trước, chỉ cần bọc `TuThuocApp()` trong `MedicineCabinetTheme`.

---

## 3. Code: Home = Tủ kính nhóm thuốc

> File: `ui/cabinet/CabinetHomeScreen.kt`

```kotlin
package com.tuthuoc.app.ui.cabinet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.tuthuoc.app.ui.theme.cabinetColors

data class MedicineGroupUi(
    val id: String,
    val label: String,          // "Hạ sốt – Giảm đau"
    val totalCount: Int,        // 4 thuốc
    val expiringSoonCount: Int, // 1 thuốc sắp hết
    val expiredCount: Int       // 0 thuốc hết
)

@Composable
fun CabinetHomeScreen(
    onGroupClick: (String) -> Unit,
    onOpenAlerts: () -> Unit
) {
    // Demo data
    val groups = listOf(
        MedicineGroupUi("pain_fever", "Hạ sốt – Giảm đau", 4, 1, 0),
        MedicineGroupUi("blood_pressure", "Thuốc huyết áp", 3, 0, 0),
        MedicineGroupUi("digestive", "Tiêu hoá – Dạ dày", 5, 1, 0),
        MedicineGroupUi("allergy", "Kháng dị ứng", 2, 0, 0),
        MedicineGroupUi("vitamins", "Vitamin – Khoáng", 6, 0, 0),
        MedicineGroupUi("emergency", "Cấp cứu", 3, 0, 0),
        MedicineGroupUi("kids", "Thuốc cho trẻ em", 3, 0, 0)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TopBar(onOpenAlerts = onOpenAlerts)

        Spacer(modifier = Modifier.height(8.dp))

        SummaryRow(
            total = 24,
            soon = 3,
            expired = 1
        )

        Spacer(modifier = Modifier.height(8.dp))

        FilterRow()

        Spacer(modifier = Modifier.height(12.dp))

        GlassCabinet(groups = groups, onGroupClick = onGroupClick)
    }
}

@Composable
private fun TopBar(onOpenAlerts: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Tủ thuốc gia đình",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.weight(1f))
        IconButton(onClick = { /* TODO search */ }) {
            Icon(Icons.Rounded.Search, contentDescription = "Tìm thuốc")
        }
        IconButton(onClick = onOpenAlerts) {
            Icon(Icons.Rounded.Notifications, contentDescription = "Cảnh báo")
        }
    }
}

@Composable
private fun SummaryRow(
    total: Int,
    soon: Int,
    expired: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$total thuốc · $soon sắp hết · $expired hết hạn",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { /* TODO: open detail list */ }) {
                Text("Xem chi tiết")
            }
        }
    }
}

@Composable
private fun FilterRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AssistChip(onClick = { /*TODO*/ }, label = { Text("Tất cả") })
        AssistChip(onClick = { /*TODO*/ }, label = { Text("Người lớn") })
        AssistChip(onClick = { /*TODO*/ }, label = { Text("Trẻ em") })
    }
}

@Composable
private fun GlassCabinet(
    groups: List<MedicineGroupUi>,
    onGroupClick: (String) -> Unit
) {
    val extra = MaterialTheme.cabinetColors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(32.dp),
                clip = false
            )
            .padding(12.dp)
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(groups.chunked(2)) { _, rowGroups ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowGroups.forEach { group ->
                        GroupCard(
                            group = group,
                            modifier = Modifier
                                .weight(1f)
                                .height(106.dp),
                            onClick = { onGroupClick(group.id) }
                        )
                    }
                    if (rowGroups.size == 1) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .height(106.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupCard(
    group: MedicineGroupUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val extra = MaterialTheme.cabinetColors
    val bgColor = when (group.id) {
        "pain_fever" -> extra.groupDaily
        "blood_pressure" -> MaterialTheme.colorScheme.secondary
        "digestive" -> extra.groupChronic
        "allergy" -> extra.groupKids
        "vitamins" -> MaterialTheme.colorScheme.tertiary
        "emergency" -> extra.groupEmergency
        "kids" -> extra.groupKids
        else -> MaterialTheme.colorScheme.primary
    }.copy(alpha = 0.15f)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = group.label,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${group.totalCount} thuốc",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusDot(color = extra.statusGood)
                StatusDot(color = extra.statusWarning)
                StatusDot(color = extra.statusDanger)
                Text(
                    text = "  ${group.expiringSoonCount} sắp hết · ${group.expiredCount} hết",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun StatusDot(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}
```

---

## 4. GroupCabinetScreen – tủ chi tiết cho 1 nhóm

> Khi click “Hạ sốt – Giảm đau” → màn này hiện **danh sách thuốc** và vẫn có cảm giác tủ kính.

```kotlin
package com.tuthuoc.app.ui.cabinet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tuthuoc.app.ui.theme.cabinetColors

data class MedicineItemUi(
    val id: String,
    val name: String,
    val activeIngredient: String?,
    val expiryDisplay: String,   // "HSD: 10/2026"
    val expiryStatus: ExpiryStatus,
    val quantityDisplay: String, // "16 viên"
    val location: String         // "Tủ phòng khách"
)

enum class ExpiryStatus { OK, SOON, EXPIRED }

@Composable
fun GroupCabinetScreen(
    groupId: String,
    onBackClick: () -> Unit,
    onMedicineClick: (String) -> Unit
) {
    // Demo data
    val groupLabel = when (groupId) {
        "pain_fever" -> "Hạ sốt – Giảm đau"
        else -> "Nhóm thuốc"
    }

    val items = listOf(
        MedicineItemUi(
            "med1", "Paracetamol 500mg", "Paracetamol",
            "HSD: 10/2026", ExpiryStatus.OK,
            "16 viên", "Tủ phòng khách"
        ),
        MedicineItemUi(
            "med2", "Efferalgan 250mg", "Paracetamol",
            "HSD: 04/2025", ExpiryStatus.SOON,
            "8 gói", "Tủ phòng ngủ"
        )
    )

    val extra = MaterialTheme.cabinetColors

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupLabel) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* open group info */ }) {
                        Icon(Icons.Rounded.Info, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Mini summary
            Text(
                text = "${items.size} thuốc trong nhóm này",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(12.dp)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items) { med ->
                        MedicineRowCard(
                            item = med,
                            onClick = { onMedicineClick(med.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicineRowCard(
    item: MedicineItemUi,
    onClick: () -> Unit
) {
    val extra = MaterialTheme.cabinetColors
    val statusColor = when (item.expiryStatus) {
        ExpiryStatus.OK -> extra.statusGood
        ExpiryStatus.SOON -> extra.statusWarning
        ExpiryStatus.EXPIRED -> extra.statusDanger
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    item.activeIngredient?.let {
                        Text(
                            text = "Hoạt chất: $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.expiryDisplay,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = item.quantityDisplay,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

> `MedicineDetailScreen` bạn đã gần đủ ở các bước trước, có thể reuse.

---

## 5. History & Settings – skeleton nhanh

### HistoryScreen – tập trung “thực tiễn & trending”

* Top: **tần suất dùng thuốc** (7 ngày / 30 ngày)
* Section “Thuốc dùng nhiều nhất gần đây”
* Section “Hạn dùng gần kề”
* Section timeline “Hoạt động gần đây”

```kotlin
@Composable
fun HistoryScreen() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lịch sử & trending") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("7 ngày gần đây", style = MaterialTheme.typography.titleMedium)
            // TODO: chart / list đơn giản

            Card { /* Top used medicines list */ }

            Card { /* Expiry soon summary */ }

            Card { /* Recent actions timeline: thêm thuốc, cập nhật số lượng, ghi nhận đã uống... */ }
        }
    }
}
```

### SettingsScreen – chọn theme, quản lý tủ, thành viên

```kotlin
@Composable
fun SettingsScreen() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Cài đặt") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Giao diện", style = MaterialTheme.typography.titleMedium)
            // Radio chọn theme: Tủ kính hiện đại / Tủ gỗ cổ điển

            Text("Tủ & thành viên", style = MaterialTheme.typography.titleMedium)
            // List tủ: Nhà chính, Túi du lịch...
            // List thành viên: Bố, mẹ, con...

            Text("Thông báo", style = MaterialTheme.typography.titleMedium)
            // Switch: nhắc hạn dùng, nhắc review tủ, nhắc giờ uống...

            Text("Khác", style = MaterialTheme.typography.titleMedium)
            // About, export dữ liệu, backup...
        }
    }
}
```

---

## 6. Tính năng “pro, thực tiễn” đề xuất từ cấu trúc này

Dựa trên UI hiện tại, bạn có thể phát triển:

### 6.1. Quản lý thuốc & tồn kho

* Mỗi thuốc có:

  * Nhiều vị trí (tủ nhà chính, túi du lịch, xe hơi…)
  * Nhiều đơn vị (viên, gói, ống, ml)
* Logic:

  * Trừ số lượng khi user log đã dùng / bỏ thuốc hết hạn
  * Cảnh báo “sắp hết” theo ngưỡng tùy chỉnh

### 6.2. Lịch sử & trending (tab History)

* Log các sự kiện:

  * Thêm thuốc / xoá thuốc
  * Cập nhật số lượng
  * Đánh dấu đã uống / hoàn thành liệu trình
* Trending:

  * Top 5 thuốc dùng nhiều nhất 30 ngày qua
  * Nhóm thuốc sử dụng nhiều: **Hạ sốt – Giảm đau** vs **Tiêu hoá…**
* Insight hữu dụng:

  * “Gia đình bạn dùng thuốc hạ sốt 4 lần trong tháng này”
  * “Có 3 thuốc đã lâu không dùng ( > 1 năm ), nên xem lại”

### 6.3. Thông minh nhưng an toàn

* Cảnh báo trùng hoạt chất:

  * Khi thêm thuốc mới vào nhóm “Hạ sốt – Giảm đau”, nếu đã có 3 loại paracetamol → popup:

    > “Bạn đang có 3 thuốc chứa paracetamol. Cẩn thận tránh uống trùng loại.”
* Cảnh báo theo thành viên:

  * Nếu một member có flag “bệnh gan” mà thuốc có cảnh báo gan → icon ⚠ trong chi tiết.

### 6.4. Dược thư mini + search

* Search theo:

  * Tên thương mại
  * Hoạt chất
  * Nhóm (Hạ sốt, Huyết áp…)
* Khi ở GroupCabinetScreen, thêm nút:

  * “Mở dược thư: Nhóm Hạ sốt – Giảm đau”
  * List các hoạt chất, warning chung (không kê liều).

### 6.5. Multi-cabinet

* Setup nhiều tủ:

  * “Nhà chính, Nhà ngoại, Túi du lịch, Xe hơi”
* Mỗi tủ có tóm tắt riêng:

  * 12 thuốc | 1 sắp hết | 0 hết
* Trên Home, thêm **chip chọn tủ** ở trên cùng.

---

## 7. Prompts chi tiết (để bạn generate UI / feature graphic)

### 7.1. Home – tủ kính nhóm thuốc (bạn đã thấy)

> A modern mobile UI for a Vietnamese “Tủ thuốc gia đình” app (Family Medicine Cabinet).
> Glassmorphism style with a large rounded glass cabinet panel filling most of the screen.
> Inside the cabinet are three shelves; on each shelf there are two rounded rectangular category cards such as “Hạ sốt – Giảm đau”, “Thuốc huyết áp”, “Tiêu hoá – Dạ dày”, “Kháng dị ứng”, “Vitamin – Khoáng”, “Cấp cứu”, “Thuốc cho trẻ em”.
> Each card shows the category name, number of medicines, and small colored status dots for expiry (green, yellow, red).
> Top of the screen shows the title “Tủ thuốc gia đình”, a summary “24 thuốc | 3 sắp hết | 1 hết”, and filter chips “Tất cả”, “Người lớn”, “Trẻ em”.
> Color palette: soft teal, blue, pastel orange, mint, clean and medical, very tidy and compact.

### 7.2. Group cabinet – chi tiết 1 nhóm

> A mobile screen for a “Hạ sốt – Giảm đau” group inside a family medicine cabinet app.
> Top app bar with back arrow and title “Hạ sốt – Giảm đau”.
> Below, a mini summary “4 thuốc trong nhóm này”.
> Main content: a semi-transparent glass panel with a vertical list of medicine cards.
> Each card shows medicine name (e.g., “Paracetamol 500mg”), active ingredient, expiry date with a colored status dot, quantity (e.g., “16 viên”), and storage location (“Tủ phòng khách”).
> Style consistent with the glass cabinet home screen, compact and information-dense but very clean.

### 7.3. History / Trending screen

> A modern analytics-style screen for a medicine cabinet app.
> Title: “Lịch sử & trending”.
> Sections: a simple usage summary for the last 7 days; a card showing “Thuốc dùng nhiều nhất” with a ranked list of medicines; another card titled “Sắp hết hạn” listing medicines approaching expiry; and a timeline of recent actions like “Thêm mới Paracetamol”, “Cập nhật số lượng Vitamin C”.
> Clean, teal and white palette, icons for pills and charts, very readable.

### 7.4. Settings / Theme picker

> A settings screen for a Vietnamese family medicine cabinet app.
> Sections: “Giao diện” with two large preview cards “Tủ kính hiện đại” and “Tủ gỗ cổ điển”; “Tủ & thành viên” listing cabinets and family members; “Thông báo” toggles for expiry alerts and review reminders.
> Simple, friendly medical style with teal accents.

---

Nếu bạn muốn bước tiếp, mình có thể:

* Viết luôn **data layer skeleton (Room entities cho Medicine, Group, Cabinet, Member, UsageLog)**
* Hoặc thiết kế thêm **Dược thư screen** & logic lọc thuốc theo hoạt chất / nhóm.

Bạn chọn hướng nào, mình triển khai tiếp luôn trên nền tảng UI này.
Quá đẹp để bắt đầu rồi 😌
Mình làm luôn **cả data layer + Dược thư UI** như bạn bảo, nhưng gọn gàng để bạn copy vào project.

---

## 1. Data layer skeleton (Room)

### 1.1. Tổng quan mô hình

* `CabinetEntity` – mỗi tủ: Nhà chính, Túi du lịch…
* `MemberEntity` – từng người trong gia đình.
* `MedicineGroupEntity` – nhóm: Hạ sốt – Giảm đau, Huyết áp, …
* `DrugMonographEntity` – dược thư theo **hoạt chất / nhóm**.
* `MedicineEntity` – 1 “mã thuốc” (Paracetamol 500mg, Efferalgan 250mg…).
* `InventoryItemEntity` – 1 lô thuốc cụ thể trong 1 tủ (HSD, số lượng…).
* `UsageLogEntity` – lịch sử: dùng thuốc, thêm/bớt, bỏ thuốc hết hạn.

> Một `MedicineEntity` → có thể link 0–1 `DrugMonographEntity` (theo `monographId`).
> Một `MedicineEntity` → có nhiều `InventoryItemEntity` ở các tủ khác nhau.

### 1.2. Entities + Database

`data/local/entity/Entities.kt`

```kotlin
package com.tuthuoc.app.data.local.entity

import androidx.room.*
import java.time.LocalDateTime
import java.time.LocalDate

// --------- BASE -------------

enum class UsageActionType { TOOK_DOSE, ADDED_STOCK, REMOVED_EXPIRED, EDITED_INFO }

// Cho converter LocalDate / LocalDateTime
class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? = value?.toString()

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? = value?.let(LocalDateTime::parse)

    @TypeConverter
    fun fromUsageActionType(value: UsageActionType?): String? = value?.name

    @TypeConverter
    fun toUsageActionType(value: String?): UsageActionType? =
        value?.let { UsageActionType.valueOf(it) }
}

// --------- CABINET & MEMBER -------------

@Entity(tableName = "cabinets")
data class CabinetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,                // "Nhà chính", "Túi du lịch"
    val description: String? = null,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,                // "Bố", "Mẹ", "Bé Na"
    val yearOfBirth: Int? = null,
    val weightKg: Float? = null,
    val notes: String? = null,       // bệnh nền, dị ứng...
    val hasLiverIssue: Boolean = false,
    val hasKidneyIssue: Boolean = false
)

// --------- GROUP & DƯỢC THƯ -------------

@Entity(tableName = "medicine_groups")
data class MedicineGroupEntity(
    @PrimaryKey val id: String,      // vd "pain_fever"
    val label: String,               // "Hạ sốt – Giảm đau"
    val iconKey: String,             // "pill", "heart", "stomach"...
    val colorKey: String             // map sang extraColors nếu muốn
)

@Entity(tableName = "drug_monographs")
data class DrugMonographEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activeIngredient: String,        // "Paracetamol"
    val therapeuticClass: String,        // "Giảm đau – hạ sốt"
    val indicationsSummary: String,      // mô tả rất ngắn
    val safetySummary: String,           // lưu ý chung
    val commonSideEffects: String?,      // gạch đầu dòng dạng text
    val specialWarnings: String?,        // thai kỳ, gan, thận...
    val tags: String? = null             // "Sốt;Đau đầu;Đau cơ"
)

// --------- MEDICINE & INVENTORY -------------

@Entity(
    tableName = "medicines",
    indices = [Index("groupId"), Index("monographId")]
)
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,                    // "Paracetamol 500mg"
    val brandName: String? = null,       // nếu cần
    val form: String,                    // "Viên nén", "Siro"
    val strength: String? = null,        // "500mg"
    val groupId: String,                 // fk -> MedicineGroupEntity.id
    val monographId: Long? = null,       // fk -> DrugMonographEntity.id
    val isPrescription: Boolean = false,
    val isForChildren: Boolean = false,
    val notes: String? = null
)

@Entity(
    tableName = "inventory_items",
    foreignKeys = [
        ForeignKey(
            entity = MedicineEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CabinetEntity::class,
            parentColumns = ["id"],
            childColumns = ["cabinetId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["ownerMemberId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("medicineId"), Index("cabinetId"), Index("ownerMemberId")]
)
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val cabinetId: Long,
    val ownerMemberId: Long? = null, // nếu là thuốc riêng của 1 người
    val quantity: Float,             // 16
    val unit: String,                // "viên", "gói", "ml"
    val expiryDate: LocalDate?,
    val locationNote: String? = null // "Ngăn trên", "Hộc trái"...
)

// --------- USAGE LOG -------------

@Entity(
    tableName = "usage_logs",
    indices = [Index("medicineId"), Index("memberId")]
)
data class UsageLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val memberId: Long?,
    val actionType: UsageActionType,
    val amount: Float?,               // +10, -2...
    val unit: String?,                // "viên"
    val at: LocalDateTime,
    val notes: String? = null
)
```

### 1.3. DAO & Database skeleton

`data/local/dao/Dao.kt`

```kotlin
package com.tuthuoc.app.data.local.dao

import androidx.room.*
import com.tuthuoc.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {

    @Query("""
        SELECT m.*, i.id AS inventoryId, i.cabinetId, i.quantity, i.unit, i.expiryDate
        FROM medicines m
        JOIN inventory_items i ON i.medicineId = m.id
        WHERE m.groupId = :groupId
        ORDER BY i.expiryDate IS NULL, i.expiryDate
    """)
    fun getInventoryForGroup(groupId: String): Flow<List<MedicineWithInventory>>

    @Query("""
        SELECT m.*, mg.label AS groupLabel
        FROM medicines m
        LEFT JOIN medicine_groups mg ON mg.id = m.groupId
        WHERE m.name LIKE '%' || :query || '%' 
           OR m.brandName LIKE '%' || :query || '%'
           OR m.id IN (
               SELECT mon.medicineId FROM medicines mon
               JOIN drug_monographs dm ON dm.id = mon.monographId
               WHERE dm.activeIngredient LIKE '%' || :query || '%'
           )
        ORDER BY m.name
        LIMIT 100
    """)
    fun searchMedicines(query: String): Flow<List<MedicineSearchRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMedicine(medicine: MedicineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventory(item: InventoryItemEntity): Long
}

// projection models
data class MedicineWithInventory(
    @Embedded val medicine: MedicineEntity,
    @ColumnInfo(name = "inventoryId") val inventoryId: Long,
    @ColumnInfo(name = "cabinetId") val cabinetId: Long,
    @ColumnInfo(name = "quantity") val quantity: Float,
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "expiryDate") val expiryDate: java.time.LocalDate?
)

data class MedicineSearchRow(
    @Embedded val medicine: MedicineEntity,
    @ColumnInfo(name = "groupLabel") val groupLabel: String?
)

@Dao
interface DrugMonographDao {

    @Query("""
        SELECT * FROM drug_monographs
        WHERE activeIngredient LIKE '%' || :query || '%'
           OR indicationsSummary LIKE '%' || :query || '%'
        ORDER BY activeIngredient
        LIMIT 100
    """)
    fun searchMonographs(query: String): Flow<List<DrugMonographEntity>>

    @Query("""
        SELECT * FROM drug_monographs
        WHERE therapeuticClass = :therapeuticClass
        ORDER BY activeIngredient
    """)
    fun getMonographsByClass(therapeuticClass: String): Flow<List<DrugMonographEntity>>

    @Query("SELECT * FROM drug_monographs WHERE id = :id")
    fun getMonograph(id: Long): Flow<DrugMonographEntity?>
}

@Dao
interface UsageLogDao {

    @Insert
    suspend fun insert(log: UsageLogEntity)

    @Query("""
        SELECT m.name, COUNT(*) as timesUsed
        FROM usage_logs u
        JOIN medicines m ON m.id = u.medicineId
        WHERE u.actionType = 'TOOK_DOSE'
          AND u.at >= :from
        GROUP BY u.medicineId
        ORDER BY timesUsed DESC
        LIMIT 10
    """)
    fun getTopUsedMedicines(from: String): Flow<List<TopUsedRow>>
}

data class TopUsedRow(
    val name: String,
    val timesUsed: Int
)
```

`data/local/AppDatabase.kt`

```kotlin
package com.tuthuoc.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tuthuoc.app.data.local.dao.*
import com.tuthuoc.app.data.local.entity.*

@Database(
    entities = [
        CabinetEntity::class,
        MemberEntity::class,
        MedicineGroupEntity::class,
        DrugMonographEntity::class,
        MedicineEntity::class,
        InventoryItemEntity::class,
        UsageLogEntity::class
    ],
    version = 1
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun drugMonographDao(): DrugMonographDao
    abstract fun usageLogDao(): UsageLogDao
}
```

---

## 2. Repository để nối UI ↔ data

`data/MedicineRepository.kt`

```kotlin
interface MedicineRepository {

    fun getGroups(): Flow<List<MedicineGroupEntity>>

    fun getInventoryForGroup(groupId: String): Flow<List<MedicineWithInventory>>

    fun searchMedicines(query: String): Flow<List<MedicineSearchRow>>

    fun searchDrugMonographs(query: String): Flow<List<DrugMonographEntity>>

    fun getMonographById(id: Long): Flow<DrugMonographEntity?>

    fun getTopUsedSince(fromIso: String): Flow<List<TopUsedRow>>

    suspend fun logUsage(medicineId: Long, memberId: Long?, action: UsageActionType, amount: Float?, unit: String?, note: String?)
}
```

Implementation: dùng các Dao ở trên là xong.

---

## 3. Dược thư (Drug Reference) – UI & logic lọc

### 3.1. Dữ liệu UI

`ui/drug/DrugReferenceViewModel.kt` (skeleton)

```kotlin
data class DrugReferenceUiState(
    val query: String = "",
    val selectedClass: String? = null,
    val classes: List<String> = emptyList(),
    val results: List<DrugMonographEntity> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class DrugReferenceViewModel @Inject constructor(
    private val repository: MedicineRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DrugReferenceUiState())
    val state: StateFlow<DrugReferenceUiState> = _state

    init {
        // TODO: load all therapeuticClass distinct list into classes
    }

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
        search()
    }

    fun onClassSelected(cls: String?) {
        _state.update { it.copy(selectedClass = cls) }
        search()
    }

    private fun search() {
        val current = _state.value
        viewModelScope.launch {
            repository
                .searchDrugMonographs(current.query)
                .collect { list ->
                    val filtered = current.selectedClass?.let { cls ->
                        list.filter { it.therapeuticClass == cls }
                    } ?: list
                    _state.update { it.copy(results = filtered) }
                }
        }
    }
}
```

### 3.2. Màn danh sách dược thư

`ui/drug/DrugReferenceScreen.kt`

```kotlin
@Composable
fun DrugReferenceScreen(
    viewModel: DrugReferenceViewModel,
    onMonographClick: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Dược thư") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Tìm theo tên thuốc / hoạt chất") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedClass == null,
                        onClick = { viewModel.onClassSelected(null) },
                        label = { Text("Tất cả nhóm") }
                    )
                }
                items(state.classes.size) { index ->
                    val cls = state.classes[index]
                    FilterChip(
                        selected = state.selectedClass == cls,
                        onClick = { viewModel.onClassSelected(cls) },
                        label = { Text(cls) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.results) { mono ->
                    DrugMonographRow(
                        monograph = mono,
                        onClick = { onMonographClick(mono.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun DrugMonographRow(
    monograph: DrugMonographEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(monograph.activeIngredient, style = MaterialTheme.typography.titleMedium)
            Text(
                text = monograph.therapeuticClass,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = monograph.indicationsSummary,
                maxLines = 2,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
```

### 3.3. Màn chi tiết dược thư

`ui/drug/DrugMonographDetailScreen.kt`

```kotlin
@Composable
fun DrugMonographDetailScreen(
    monographId: Long,
    viewModel: DrugMonographDetailViewModel,
    onBackClick: () -> Unit
) {
    val ui by viewModel.state.collectAsState()

    LaunchedEffect(monographId) {
        viewModel.load(monographId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ui.title ?: "Dược thư") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (ui.monograph == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val m = ui.monograph!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Text(m.activeIngredient, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = m.therapeuticClass,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Divider()

                SectionCard(title = "Công dụng") {
                    Text(m.indicationsSummary)
                }

                SectionCard(title = "Lưu ý & an toàn") {
                    Text(m.safetySummary)
                    m.specialWarnings?.takeIf { it.isNotBlank() }?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(it)
                    }
                }

                m.commonSideEffects?.takeIf { it.isNotBlank() }?.let {
                    SectionCard(title = "Tác dụng phụ thường gặp") {
                        Text(it)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Thông tin mang tính tham khảo, không thay thế ý kiến bác sĩ.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
```

> ViewModel `DrugMonographDetailViewModel` chỉ cần lấy từ `repository.getMonographById(id)` là xong.

---

## 4. Link mọi thứ với nhau

* **Từ MedicineDetailScreen**: nút “Xem chi tiết trong Dược thư” → `navController.navigate("drugMonograph/${monographId}")`.
* **Từ GroupCabinetScreen**: có thể thêm nút “Xem dược thư nhóm này” → open `DrugReferenceScreen` với `selectedClass = nhóm tương ứng`.
* **Tab History** dùng `UsageLogDao` để hiển thị “Thuốc dùng nhiều nhất”.

---

Nếu bạn muốn vòng sau, mình có thể:

* Thêm **mẫu seed data JSON** cho `MedicineGroupEntity` + `DrugMonographEntity` (những nhóm cơ bản, 10–20 hoạt chất phổ biến),
* Hoặc thiết kế **flow thêm thuốc mới** (chọn nhóm, chọn monograph, nhập HSD + số lượng + tủ) theo đúng data model này.


Ok, mình làm trọn combo: **seed JSON + flow thêm thuốc mới** luôn nha 😎

---

# 1. Seed data JSON

## 1.1. Nhóm thuốc – `assets/seed/medicine_groups.json`

Giả định mapping thẳng sang `MedicineGroupEntity`:

```json
[
  {
    "id": "pain_fever",
    "label": "Hạ sốt – Giảm đau",
    "iconKey": "pill",
    "colorKey": "teal"
  },
  {
    "id": "blood_pressure",
    "label": "Thuốc hạ huyết áp",
    "iconKey": "heart",
    "colorKey": "blue"
  },
  {
    "id": "digestive",
    "label": "Tiêu hoá – Dạ dày",
    "iconKey": "stomach",
    "colorKey": "orange"
  },
  {
    "id": "allergy",
    "label": "Kháng dị ứng",
    "iconKey": "allergy",
    "colorKey": "purple"
  },
  {
    "id": "antibiotic",
    "label": "Kháng sinh thường dùng",
    "iconKey": "bacteria",
    "colorKey": "red"
  },
  {
    "id": "respiratory",
    "label": "Ho – Hô hấp",
    "iconKey": "lungs",
    "colorKey": "indigo"
  },
  {
    "id": "vitamins",
    "label": "Vitamin – Khoáng",
    "iconKey": "vitamin",
    "colorKey": "amber"
  },
  {
    "id": "emergency",
    "label": "Cấp cứu tại nhà",
    "iconKey": "first_aid",
    "colorKey": "rose"
  },
  {
    "id": "dermatology",
    "label": "Da liễu – Ngoài da",
    "iconKey": "skin",
    "colorKey": "green"
  },
  {
    "id": "kids",
    "label": "Thuốc cho trẻ em",
    "iconKey": "teddy",
    "colorKey": "cyan"
  }
]
```

Bạn load file này lên và insert vào `medicine_groups` khi khởi tạo DB.

---

## 1.2. Dược thư – `assets/seed/drug_monographs.json`

Mapping sang `DrugMonographEntity`.
`id` ở đây chỉ là seed; Room có `autoGenerate = true` nên nếu muốn, bạn bỏ trường `id` khi insert.

```json
[
  {
    "id": 1,
    "activeIngredient": "Paracetamol",
    "therapeuticClass": "Hạ sốt – Giảm đau",
    "indicationsSummary": "Giảm đau nhẹ đến vừa và hạ sốt trong các trường hợp cảm, nhiễm virus, sau tiêm, đau đầu, đau cơ.",
    "safetySummary": "Không dùng quá liều khuyến cáo ghi trên nhãn. Thận trọng nếu có bệnh gan, uống nhiều rượu hoặc đang dùng thuốc khác cũng chứa paracetamol.",
    "commonSideEffects": "Buồn nôn, khó chịu nhẹ vùng thượng vị; hiếm gặp phát ban dị ứng.",
    "specialWarnings": "Quá liều có thể gây tổn thương gan nặng. Không tự dùng kéo dài trên 3–5 ngày liên tục nếu không có chỉ định bác sĩ.",
    "tags": "Sốt;Đau đầu;Đau cơ"
  },
  {
    "id": 2,
    "activeIngredient": "Ibuprofen",
    "therapeuticClass": "Giảm đau – Kháng viêm",
    "indicationsSummary": "Giảm đau nhẹ đến vừa, chống viêm trong đau cơ xương, đau răng, đau đầu, đau bụng kinh, sốt khi các thuốc khác không phù hợp.",
    "safetySummary": "Nên uống sau ăn. Thận trọng ở người có tiền sử loét dạ dày – tá tràng, bệnh tim mạch, suy thận.",
    "commonSideEffects": "Đầy bụng, ợ nóng, đau thượng vị; nhức đầu, chóng mặt nhẹ.",
    "specialWarnings": "Không lạm dụng ở người cao tuổi hoặc có bệnh lý tim mạch, thận. Tránh dùng đồng thời với nhiều NSAID khác.",
    "tags": "Đau khớp;Đau cơ;Đau răng"
  },
  {
    "id": 3,
    "activeIngredient": "Aspirin liều thấp",
    "therapeuticClass": "Thuốc tim mạch – Kháng kết tập tiểu cầu",
    "indicationsSummary": "Dùng liều thấp theo chỉ định bác sĩ để phòng ngừa biến cố tim mạch ở một số đối tượng nguy cơ.",
    "safetySummary": "Không tự ý dùng hoặc ngưng mà không hỏi ý kiến bác sĩ. Nguy cơ chảy máu tăng khi phối hợp với thuốc chống đông.",
    "commonSideEffects": "Đau thượng vị, khó chịu tiêu hoá, bầm tím dễ hơn.",
    "specialWarnings": "Không dùng cho trẻ em do nguy cơ hội chứng Reye. Thận trọng với người có tiền sử loét dạ dày – tá tràng, hen do aspirin.",
    "tags": "Tim mạch;Đột quỵ;Huyết khối"
  },
  {
    "id": 4,
    "activeIngredient": "Loperamide",
    "therapeuticClass": "Tiêu hoá – Chống tiêu chảy",
    "indicationsSummary": "Giảm triệu chứng tiêu chảy cấp không biến chứng ở người lớn khi không có dấu hiệu mất nước nặng, sốt cao hoặc máu trong phân.",
    "safetySummary": "Không dùng kéo dài. Nếu sau 2 ngày không cải thiện, cần đi khám. Bù nước và điện giải vẫn là quan trọng nhất.",
    "commonSideEffects": "Táo bón nhẹ, chướng bụng, buồn nôn.",
    "specialWarnings": "Không dùng cho trẻ nhỏ trừ khi có chỉ định bác sĩ. Không dùng khi nghi ngờ nhiễm trùng ruột nặng.",
    "tags": "Tiêu chảy;Rối loạn tiêu hoá"
  },
  {
    "id": 5,
    "activeIngredient": "Dung dịch bù nước điện giải (ORS)",
    "therapeuticClass": "Tiêu hoá – Bù nước",
    "indicationsSummary": "Bù nước và điện giải trong tiêu chảy, nôn, mất nước nhẹ đến vừa.",
    "safetySummary": "Hoà tan đúng tỉ lệ hướng dẫn. Uống từng ngụm nhỏ, chia nhiều lần.",
    "commonSideEffects": "Thường dung nạp tốt; đôi khi đầy bụng nhẹ.",
    "specialWarnings": "Mất nước nặng (mệt nhiều, khát nhiều, tiểu ít, lơ mơ) cần đi cấp cứu thay vì tự điều trị tại nhà.",
    "tags": "Tiêu chảy;Mất nước;Sốt cao"
  },
  {
    "id": 6,
    "activeIngredient": "Omeprazole",
    "therapeuticClass": "Tiêu hoá – Giảm tiết acid dạ dày",
    "indicationsSummary": "Giảm triệu chứng ợ nóng, trào ngược, đau vùng thượng vị do tăng tiết acid hoặc loét dạ dày – tá tràng theo chỉ định bác sĩ.",
    "safetySummary": "Thường dùng buổi sáng trước ăn. Không tự dùng kéo dài nếu chưa có chẩn đoán rõ ràng.",
    "commonSideEffects": "Đau đầu, buồn nôn, đầy bụng.",
    "specialWarnings": "Dùng dài ngày cần được bác sĩ theo dõi; có thể làm thay đổi hấp thu một số thuốc khác.",
    "tags": "Trào ngược;Viêm loét dạ dày"
  },
  {
    "id": 7,
    "activeIngredient": "Antacid phối hợp (nhôm – magnesi)",
    "therapeuticClass": "Tiêu hoá – Trung hoà acid",
    "indicationsSummary": "Giảm nhanh triệu chứng ợ nóng, nóng rát thượng vị do tăng acid dạ dày.",
    "safetySummary": "Uống cách xa các thuốc khác ít nhất 2 giờ vì có thể làm giảm hấp thu thuốc.",
    "commonSideEffects": "Táo bón (muối nhôm) hoặc tiêu chảy (muối magnesi).",
    "specialWarnings": "Người suy thận nặng cần hỏi ý kiến bác sĩ trước khi dùng.",
    "tags": "Ợ nóng;Đầy bụng;Đau dạ dày"
  },
  {
    "id": 8,
    "activeIngredient": "Cetirizine",
    "therapeuticClass": "Kháng histamin thế hệ 2",
    "indicationsSummary": "Giảm triệu chứng dị ứng như hắt hơi, chảy mũi, ngứa mũi, mề đay, ngứa da.",
    "safetySummary": "Có thể gây buồn ngủ nhẹ ở một số người; nên dùng buổi tối khi mới bắt đầu.",
    "commonSideEffects": "Khô miệng, buồn ngủ nhẹ, mệt mỏi.",
    "specialWarnings": "Thận trọng khi lái xe, vận hành máy móc nếu cảm thấy buồn ngủ. Điều chỉnh liều ở người suy thận.",
    "tags": "Viêm mũi dị ứng;Mề đay;Ngứa da"
  },
  {
    "id": 9,
    "activeIngredient": "Loratadine",
    "therapeuticClass": "Kháng histamin thế hệ 2",
    "indicationsSummary": "Điều trị triệu chứng viêm mũi dị ứng, mề đay mạn tính.",
    "safetySummary": "Ít gây buồn ngủ hơn kháng histamin thế hệ 1 nhưng vẫn nên chú ý trong những ngày đầu dùng.",
    "commonSideEffects": "Đau đầu, khô miệng, mệt nhẹ.",
    "specialWarnings": "Điều chỉnh liều ở người suy gan nặng.",
    "tags": "Viêm mũi dị ứng;Mề đay"
  },
  {
    "id": 10,
    "activeIngredient": "Chlorpheniramine",
    "therapeuticClass": "Kháng histamin thế hệ 1",
    "indicationsSummary": "Giảm triệu chứng dị ứng nhưng thường gây buồn ngủ nhiều, hay gặp trong một số thuốc cảm lạnh phối hợp.",
    "safetySummary": "Không lái xe, vận hành máy móc sau khi uống. Tránh dùng chung với rượu hoặc thuốc an thần khác.",
    "commonSideEffects": "Buồn ngủ, khô miệng, bí tiểu, táo bón.",
    "specialWarnings": "Không phù hợp cho người lớn tuổi có bệnh tuyến tiền liệt, glaucoma góc đóng.",
    "tags": "Dị ứng;Thuốc cảm"
  },
  {
    "id": 11,
    "activeIngredient": "Amlodipine",
    "therapeuticClass": "Thuốc hạ huyết áp – Chẹn kênh canxi",
    "indicationsSummary": "Điều trị tăng huyết áp và đau thắt ngực mạn tính theo chỉ định bác sĩ.",
    "safetySummary": "Dùng mỗi ngày một lần, thường không được tự ý ngưng đột ngột.",
    "commonSideEffects": "Phù mắt cá chân nhẹ, đỏ bừng mặt, nhức đầu.",
    "specialWarnings": "Mọi điều chỉnh liều cần theo dõi huyết áp và do bác sĩ chỉ định.",
    "tags": "Tăng huyết áp;Đau thắt ngực"
  },
  {
    "id": 12,
    "activeIngredient": "Losartan",
    "therapeuticClass": "Thuốc hạ huyết áp – Ức chế thụ thể angiotensin",
    "indicationsSummary": "Điều trị tăng huyết áp, có thể dùng ở bệnh nhân đái tháo đường có tổn thương thận theo chỉ định bác sĩ.",
    "safetySummary": "Không tự ý phối hợp với các thuốc lợi tiểu, bổ sung kali hoặc thuốc ức chế men chuyển nếu không có hướng dẫn.",
    "commonSideEffects": "Chóng mặt, mệt nhẹ, đôi khi tăng kali máu.",
    "specialWarnings": "Không dùng cho phụ nữ có thai. Cần xét nghiệm chức năng thận định kỳ ở bệnh nhân nguy cơ.",
    "tags": "Tăng huyết áp;Bệnh thận"
  },
  {
    "id": 13,
    "activeIngredient": "Vitamin C",
    "therapeuticClass": "Vitamin – Khoáng chất",
    "indicationsSummary": "Bổ sung vitamin C khi khẩu phần ăn không đủ hoặc trong một số giai đoạn cơ thể cần nhiều hơn.",
    "safetySummary": "Không nên dùng liều rất cao kéo dài nếu không có chỉ định.",
    "commonSideEffects": "Rối loạn tiêu hoá nhẹ, tăng nguy cơ sỏi thận oxalat nếu dùng liều cao lâu ngày.",
    "specialWarnings": "Người có tiền sử sỏi thận cần hỏi ý kiến bác sĩ trước khi dùng liều cao.",
    "tags": "Bổ sung;Mệt mỏi;Đề kháng"
  },
  {
    "id": 14,
    "activeIngredient": "Multivitamin tổng hợp",
    "therapeuticClass": "Vitamin – Khoáng chất",
    "indicationsSummary": "Bổ sung nhiều vitamin và khoáng chất khi chế độ ăn không cân đối hoặc trong thời kỳ hồi phục.",
    "safetySummary": "Không uống quá liều khuyến cáo. Không nên dùng song song nhiều chế phẩm multivitamin khác nhau.",
    "commonSideEffects": "Rối loạn tiêu hoá nhẹ, nước tiểu vàng sẫm do một số vitamin tan trong nước.",
    "specialWarnings": "Người có bệnh gan, thận hoặc rối loạn chuyển hoá sắt nên hỏi ý kiến bác sĩ.",
    "tags": "Bổ sung;Mệt mỏi;Suy nhược"
  },
  {
    "id": 15,
    "activeIngredient": "Dung dịch sát khuẩn chứa povidone-iod",
    "therapeuticClass": "Sát khuẩn ngoài da",
    "indicationsSummary": "Sát khuẩn vết thương nhỏ, vết trầy xước, vùng da cần làm sạch trước khi băng.",
    "safetySummary": "Chỉ dùng ngoài da, không bôi trên diện rộng lâu dài, tránh dùng cho người dị ứng với iod.",
    "commonSideEffects": "Kích ứng da nhẹ, khô da.",
    "specialWarnings": "Người có bệnh tuyến giáp cần thận trọng khi dùng trên diện rộng hoặc kéo dài.",
    "tags": "Vết thương nhỏ;Sát khuẩn"
  }
]
```

Đủ 15 hoạt chất phổ biến, chia được vào các nhóm chính của bạn.

---

# 2. Flow thêm thuốc mới (Add Medicine Flow)

Mình thiết kế **đa bước, rất thực tế**, gói trong 1 `AddMedicineScreen` + `ViewModel`.

## 2.1. UX flow

**Trigger:**

* FAB `+` ở Home
* Hoặc ô `+` trong mỗi nhóm → preselect group

### Step 1 – Chọn nhóm thuốc

* Title: *“Thêm thuốc mới”*
* Grid / list các nhóm (card nhỏ giống Home).
* User chọn: `Hạ sốt – Giảm đau`, `Hạ huyết áp`, …

➜ `selectedGroupId`.

---

### Step 2 – Chọn dược thư (monograph) hoặc tự nhập

* Search bar: “Tìm theo hoạt chất (Paracetamol, Cetirizine…)”
* List từ `drug_monographs` filter theo `therapeuticClass` (nhóm vừa chọn).
* Auto-suggest: nếu chọn `Hạ sốt – Giảm đau` → list Paracetamol, Ibuprofen…

UI:

* Radio:

  * (●) Chọn từ dược thư
  * ( ) Tự nhập thông tin thuốc

Nếu chọn dược thư:

* Tap 1 dòng → preview ngắn (activeIngredient + therapeuticClass).
* Lưu `selectedMonographId`.

Nếu chọn “Tự nhập”: bỏ qua monograph.

---

### Step 3 – Thông tin thuốc (Medicine)

Fields:

* Tên thuốc hiển thị: `TextField` (vd: “Paracetamol 500mg Hapacol”)
* Tên thương mại (optional)
* Dạng bào chế: `ExposedDropdown` (“Viên nén”, “Siro”, “Gói bột”, “Ống uống”…)
* Hàm lượng: Text (`500 mg`, `250 mg`,…)
* Tick:

  * `Thuốc kê đơn` (Rx)
  * `Dành cho trẻ em` (checkbox)

Nếu step 2 chọn monograph, bạn có thể:

* Pre-fill:

  * Dạng gợi ý: `Viên nén`
  * Không bắt buộc, user vẫn sửa được.

➜ Sau step này, tạo `MedicineEntity` (nhưng có thể defer đến cuối flow).

---

### Step 4 – Thông tin tồn kho (Inventory)

Fields:

* Chọn **Tủ**: `CabinetSelector` (chip: “Nhà chính, Túi du lịch…”).
* Chọn **Chủ/đối tượng**:

  * `[Không chỉ định]`, `[Bố]`, `[Mẹ]`, `[Bé Na]`…
* Số lượng: `TextField + unit dropdown`:

  * `16`  | `viên`
  * `120` | `ml`
* Hạn dùng: `DatePicker` → lưu `LocalDate`.
* Vị trí trong tủ: text ngắn: “Ngăn trên bên phải”.

Button:

* `Lưu vào tủ` (primary)
* Khi nhấn:

  1. Tạo / upsert `MedicineEntity`
  2. Tạo `InventoryItemEntity`
  3. Ghi 1 `UsageLog` loại `ADDED_STOCK` (optional)

Sau khi thành công:

* Snackbar: “Đã thêm Paracetamol 500mg vào Hạ sốt – Giảm đau (Nhà chính)”
* Điều hướng:

  * Pop về `GroupCabinetScreen` hoặc Home.

---

## 2.2. Skeleton ViewModel

```kotlin
enum class AddMedicineStep { GROUP, MONOGRAPH, MEDICINE_INFO, INVENTORY }

data class AddMedicineUiState(
    val step: AddMedicineStep = AddMedicineStep.GROUP,
    val selectedGroupId: String? = null,
    val selectedMonographId: Long? = null,

    // Step 2
    val monographQuery: String = "",
    val monographSuggestions: List<DrugMonographEntity> = emptyList(),

    // Step 3 – medicine info
    val name: String = "",
    val brandName: String = "",
    val form: String = "",
    val strength: String = "",
    val isPrescription: Boolean = false,
    val isForChildren: Boolean = false,

    // Step 4 – inventory
    val selectedCabinetId: Long? = null,
    val selectedOwnerId: Long? = null,
    val quantity: String = "",
    val unit: String = "viên",
    val expiryDate: LocalDate? = null,
    val locationNote: String = ""
)

@HiltViewModel
class AddMedicineViewModel @Inject constructor(
    private val repository: MedicineRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(AddMedicineUiState())
    val state: StateFlow<AddMedicineUiState> = _state

    fun selectGroup(groupId: String) {
        _state.update {
            it.copy(
                selectedGroupId = groupId,
                step = AddMedicineStep.MONOGRAPH
            )
        }
    }

    fun onMonographQueryChange(q: String) {
        _state.update { it.copy(monographQuery = q) }
        viewModelScope.launch {
            repository.searchDrugMonographs(q).collect { list ->
                _state.update { s -> s.copy(monographSuggestions = list) }
            }
        }
    }

    fun selectMonograph(id: Long?) {
        _state.update {
            it.copy(
                selectedMonographId = id,
                step = AddMedicineStep.MEDICINE_INFO
            )
        }
        // TODO: nếu muốn, prefill form, strength...
    }

    fun goToInventoryStep() {
        _state.update { it.copy(step = AddMedicineStep.INVENTORY) }
    }

    fun updateMedicineField(name: String? = null, brandName: String? = null, form: String? = null,
                            strength: String? = null, isRx: Boolean? = null, isKids: Boolean? = null) {
        _state.update {
            it.copy(
                name = name ?: it.name,
                brandName = brandName ?: it.brandName,
                form = form ?: it.form,
                strength = strength ?: it.strength,
                isPrescription = isRx ?: it.isPrescription,
                isForChildren = isKids ?: it.isForChildren
            )
        }
    }

    fun updateInventoryField(
        cabinetId: Long? = null,
        ownerId: Long? = null,
        quantity: String? = null,
        unit: String? = null,
        expiry: LocalDate? = null,
        location: String? = null
    ) {
        _state.update {
            it.copy(
                selectedCabinetId = cabinetId ?: it.selectedCabinetId,
                selectedOwnerId = ownerId ?: it.selectedOwnerId,
                quantity = quantity ?: it.quantity,
                unit = unit ?: it.unit,
                expiryDate = expiry ?: it.expiryDate,
                locationNote = location ?: it.locationNote
            )
        }
    }

    suspend fun save(): Long {
        val s = _state.value
        val groupId = requireNotNull(s.selectedGroupId) { "Group not selected" }
        val cabinetId = requireNotNull(s.selectedCabinetId) { "Cabinet not selected" }

        // 1. Tạo hoặc cập nhật Medicine
        val medicine = MedicineEntity(
            id = 0,
            name = s.name.ifBlank { "Thuốc mới" },
            brandName = s.brandName.ifBlank { null },
            form = s.form.ifBlank { "Không rõ dạng" },
            strength = s.strength.ifBlank { null },
            groupId = groupId,
            monographId = s.selectedMonographId,
            isPrescription = s.isPrescription,
            isForChildren = s.isForChildren,
            notes = null
        )
        val medicineId = repository.upsertMedicine(medicine) // thêm hàm suspend trong repo

        // 2. Tạo Inventory
        val qty = s.quantity.toFloatOrNull() ?: 0f
        val inventory = InventoryItemEntity(
            id = 0,
            medicineId = medicineId,
            cabinetId = cabinetId,
            ownerMemberId = s.selectedOwnerId,
            quantity = qty,
            unit = s.unit,
            expiryDate = s.expiryDate,
            locationNote = s.locationNote.ifBlank { null }
        )
        repository.upsertInventory(inventory)

        // 3. Log
        repository.logUsage(
            medicineId = medicineId,
            memberId = s.selectedOwnerId,
            action = UsageActionType.ADDED_STOCK,
            amount = qty,
            unit = s.unit,
            note = "Thêm mới vào tủ"
        )

        return medicineId
    }
}
```

UI cho từng bước bạn có thể reuse style glass hiện có (card, chip, list).
Quan trọng là logic & data đã khớp với mô hình Room + dược thư rồi.

---
Được, chơi full combo luôn 😎
Mình làm 2 phần:

1. **UI Compose 4 bước thêm thuốc mới** (gắn với ViewModel AddMedicine)
2. **Thiết kế JSON backup/import toàn bộ tủ thuốc** + skeleton code export/import

Mình cố gắng viết sao để bạn **copy vào project** là ráp được luôn.

---

# 1. UI Compose – Flow thêm thuốc 4 bước

## 1.1. Cập nhật nhẹ `AddMedicineUiState`

Thêm list nhóm, tủ, thành viên, unit:

```kotlin
data class AddMedicineUiState(
    val step: AddMedicineStep = AddMedicineStep.GROUP,

    // Step 1
    val groups: List<MedicineGroupUi> = emptyList(),
    val selectedGroupId: String? = null,

    // Step 2
    val selectedMonographId: Long? = null,
    val monographQuery: String = "",
    val monographSuggestions: List<DrugMonographEntity> = emptyList(),
    val useMonograph: Boolean = true, // true = dùng dược thư, false = tự nhập

    // Step 3 – medicine info
    val name: String = "",
    val brandName: String = "",
    val form: String = "",
    val strength: String = "",
    val isPrescription: Boolean = false,
    val isForChildren: Boolean = false,

    // Step 4 – inventory
    val cabinets: List<CabinetEntity> = emptyList(),
    val members: List<MemberEntity> = emptyList(),
    val selectedCabinetId: Long? = null,
    val selectedOwnerId: Long? = null,
    val quantity: String = "",
    val unit: String = "viên",
    val availableUnits: List<String> = listOf("viên", "gói", "ml", "ống", "lọ"),
    val expiryDate: LocalDate? = null,
    val locationNote: String = ""
)
```

`MedicineGroupUi` có thể dùng lại từ Home (id + label + iconKey).

> Phần load `groups/cabinets/members` bạn làm trong `init {}` của ViewModel bằng repository; ở đây mình tập trung vào UI.

---

## 1.2. AddMedicineScreen – khung chung & step indicator

**File gợi ý:** `ui/add/AddMedicineScreen.kt`

```kotlin
@Composable
fun AddMedicineScreen(
    viewModel: AddMedicineViewModel,
    onClose: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var isSaving by remember { mutableStateOf(false) }

    val canGoNext = remember(state) {
        when (state.step) {
            AddMedicineStep.GROUP ->
                state.selectedGroupId != null
            AddMedicineStep.MONOGRAPH ->
                true // luôn cho đi tiếp, có/không chọn monograph đều được
            AddMedicineStep.MEDICINE_INFO ->
                state.name.isNotBlank()
            AddMedicineStep.INVENTORY ->
                state.selectedCabinetId != null &&
                        state.quantity.toFloatOrNull() != null
        }
    }

    LaunchedEffect(isSaving) {
        if (isSaving) {
            try {
                val id = viewModel.save()
                onSaved(id)
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Lỗi khi lưu thuốc, vui lòng thử lại.")
            } finally {
                isSaving = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thêm thuốc mới") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            StepHeader(
                current = state.step,
                onStepTitle = { step ->
                    when (step) {
                        AddMedicineStep.GROUP -> "Chọn nhóm thuốc"
                        AddMedicineStep.MONOGRAPH -> "Chọn dược thư"
                        AddMedicineStep.MEDICINE_INFO -> "Thông tin thuốc"
                        AddMedicineStep.INVENTORY -> "Thêm vào tủ"
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Nội dung từng step
            when (state.step) {
                AddMedicineStep.GROUP -> StepGroupSelection(
                    state = state,
                    onGroupSelected = viewModel::selectGroup
                )

                AddMedicineStep.MONOGRAPH -> StepMonographSelection(
                    state = state,
                    onQueryChange = viewModel::onMonographQueryChange,
                    onUseMonographChange = { use -> viewModel.toggleUseMonograph(use) },
                    onMonographSelected = { id -> viewModel.selectMonograph(id) },
                    onSkip = { viewModel.selectMonograph(null) }
                )

                AddMedicineStep.MEDICINE_INFO -> StepMedicineInfo(
                    state = state,
                    onChange = viewModel::updateMedicineField
                )

                AddMedicineStep.INVENTORY -> StepInventoryInfo(
                    state = state,
                    onInventoryChange = viewModel::updateInventoryField
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Thanh điều hướng bước
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = {
                        when (state.step) {
                            AddMedicineStep.GROUP -> onClose()
                            AddMedicineStep.MONOGRAPH ->
                                viewModel.goToStep(AddMedicineStep.GROUP)
                            AddMedicineStep.MEDICINE_INFO ->
                                viewModel.goToStep(AddMedicineStep.MONOGRAPH)
                            AddMedicineStep.INVENTORY ->
                                viewModel.goToStep(AddMedicineStep.MEDICINE_INFO)
                        }
                    }
                ) {
                    Text(if (state.step == AddMedicineStep.GROUP) "Huỷ" else "Quay lại")
                }

                Button(
                    onClick = {
                        when (state.step) {
                            AddMedicineStep.GROUP ->
                                viewModel.goToStep(AddMedicineStep.MONOGRAPH)
                            AddMedicineStep.MONOGRAPH ->
                                viewModel.goToStep(AddMedicineStep.MEDICINE_INFO)
                            AddMedicineStep.MEDICINE_INFO ->
                                viewModel.goToStep(AddMedicineStep.INVENTORY)
                            AddMedicineStep.INVENTORY -> {
                                isSaving = true
                            }
                        }
                    },
                    enabled = canGoNext && !isSaving
                ) {
                    if (state.step == AddMedicineStep.INVENTORY) {
                        Text(if (isSaving) "Đang lưu..." else "Lưu vào tủ")
                    } else {
                        Text("Tiếp tục")
                    }
                }
            }
        }
    }
}

@Composable
private fun StepHeader(
    current: AddMedicineStep,
    onStepTitle: (AddMedicineStep) -> String
) {
    val steps = AddMedicineStep.values().toList()
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            steps.forEach { step ->
                val selected = step == current
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = onStepTitle(current),
            style = MaterialTheme.typography.titleMedium
        )
    }
}
```

ViewModel cần thêm:

```kotlin
fun toggleUseMonograph(use: Boolean) {
    _state.update { it.copy(useMonograph = use) }
}

fun goToStep(step: AddMedicineStep) {
    _state.update { it.copy(step = step) }
}
```

---

## 1.3. Step 1 – Chọn nhóm thuốc (tủ kính mini)

```kotlin
@Composable
fun StepGroupSelection(
    state: AddMedicineUiState,
    onGroupSelected: (String) -> Unit
) {
    if (state.groups.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Đang tải danh sách nhóm thuốc…")
        }
        return
    }

    Text(
        text = "Chọn nhóm phù hợp với thuốc bạn muốn thêm",
        style = MaterialTheme.typography.bodyMedium
    )

    Spacer(modifier = Modifier.height(8.dp))

    // giống mini cabinet: 2 card / hàng
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxHeight()
    ) {
        items(state.groups.chunked(2)) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { group ->
                    val selected = group.id == state.selectedGroupId
                    GroupSelectCard(
                        group = group,
                        selected = selected,
                        onClick = { onGroupSelected(group.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GroupSelectCard(
    group: MedicineGroupUi,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected)
        MaterialTheme.colorScheme.primary
    else
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Card(
        modifier = modifier.height(96.dp),
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(group.label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "Nhóm: ${group.id}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

---

## 1.4. Step 2 – Chọn dược thư (hoặc tự nhập)

```kotlin
@Composable
fun StepMonographSelection(
    state: AddMedicineUiState,
    onQueryChange: (String) -> Unit,
    onUseMonographChange: (Boolean) -> Unit,
    onMonographSelected: (Long) -> Unit,
    onSkip: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Bạn có muốn chọn thuốc dựa trên hoạt chất trong dược thư không?",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.useMonograph,
                onClick = { onUseMonographChange(true) },
                label = { Text("Dùng dược thư") }
            )
            FilterChip(
                selected = !state.useMonograph,
                onClick = { onUseMonographChange(false) },
                label = { Text("Tự nhập") }
            )
        }

        if (!state.useMonograph) {
            Text(
                "Bạn sẽ tự nhập thông tin thuốc ở bước sau.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onSkip) {
                Text("Bỏ qua dược thư, tiếp tục")
            }
            return
        }

        OutlinedTextField(
            value = state.monographQuery,
            onValueChange = onQueryChange,
            label = { Text("Tìm hoạt chất (VD: Paracetamol, Cetirizine…)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (state.monographSuggestions.isEmpty() && state.monographQuery.isNotBlank()) {
            Text(
                text = "Không tìm thấy hoạt chất phù hợp.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(state.monographSuggestions) { mono ->
                    Card(
                        onClick = { onMonographSelected(mono.id) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(mono.activeIngredient, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = mono.therapeuticClass,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            mono.indicationsSummary.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        TextButton(onClick = onSkip) {
            Text("Không chọn hoạt chất, tiếp tục")
        }
    }
}
```

---

## 1.5. Step 3 – Thông tin thuốc

```kotlin
@Composable
fun StepMedicineInfo(
    state: AddMedicineUiState,
    onChange: (
        name: String?,
        brandName: String?,
        form: String?,
        strength: String?,
        isRx: Boolean?,
        isKids: Boolean?
    ) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = state.name,
            onValueChange = { onChange(it, null, null, null, null, null) },
            label = { Text("Tên thuốc hiển thị *") },
            placeholder = { Text("VD: Paracetamol 500mg Hapacol") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = state.brandName,
            onValueChange = { onChange(null, it, null, null, null, null) },
            label = { Text("Tên thương mại (nếu có)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.form,
                onValueChange = { onChange(null, null, it, null, null, null) },
                label = { Text("Dạng bào chế") },
                placeholder = { Text("Viên nén, Siro…") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = state.strength,
                onValueChange = { onChange(null, null, null, it, null, null) },
                label = { Text("Hàm lượng") },
                placeholder = { Text("500mg, 250mg/5ml…") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.isPrescription,
                    onCheckedChange = { onChange(null, null, null, null, it, null) }
                )
                Text("Thuốc kê đơn")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.isForChildren,
                    onCheckedChange = { onChange(null, null, null, null, null, it) }
                )
                Text("Thuốc cho trẻ em")
            }
        }

        Text(
            text = "Bạn có thể chỉnh lại thông tin sau này trong chi tiết thuốc.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
```

---

## 1.6. Step 4 – Thêm vào tủ (inventory)

Phần chọn tủ & thành viên dùng chip cho nhanh.

```kotlin
@Composable
fun StepInventoryInfo(
    state: AddMedicineUiState,
    onInventoryChange: (
        cabinetId: Long?,
        ownerId: Long?,
        quantity: String?,
        unit: String?,
        expiry: LocalDate?,
        location: String?
    ) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Chọn tủ lưu thuốc", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.cabinets) { cab ->
                val selected = cab.id == state.selectedCabinetId
                FilterChip(
                    selected = selected,
                    onClick = { onInventoryChange(cab.id, null, null, null, null, null) },
                    label = { Text(cab.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text("Thuốc này thuộc về", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.selectedOwnerId == null,
                    onClick = { onInventoryChange(null, null, null, null, null, null) },
                    label = { Text("Cả nhà") }
                )
            }
            items(state.members) { mem ->
                val selected = mem.id == state.selectedOwnerId
                FilterChip(
                    selected = selected,
                    onClick = { onInventoryChange(null, mem.id, null, null, null, null) },
                    label = { Text(mem.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.quantity,
                onValueChange = { onInventoryChange(null, null, it, null, null, null) },
                label = { Text("Số lượng *") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            // đơn vị đơn giản bằng ExposedDropdown
            var unitExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = unitExpanded,
                onExpandedChange = { unitExpanded = !unitExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = state.unit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Đơn vị") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = unitExpanded,
                    onDismissRequest = { unitExpanded = false }
                ) {
                    state.availableUnits.forEach { u ->
                        DropdownMenuItem(
                            text = { Text(u) },
                            onClick = {
                                unitExpanded = false
                                onInventoryChange(null, null, null, u, null, null)
                            }
                        )
                    }
                }
            }
        }

        // HSD: tuỳ bạn dùng date picker gì (Material3 date picker)
        OutlinedTextField(
            value = state.expiryDate?.toString() ?: "",
            onValueChange = { /* open date picker thay vì nhập tay */ },
            label = { Text("Hạn dùng (tuỳ chọn)") },
            placeholder = { Text("YYYY-MM-DD") },
            modifier = Modifier.fillMaxWidth(),
            enabled = false // vì bạn sẽ dùng dialog date picker
        )
        Text(
            text = "Bạn có thể chọn hạn dùng bằng lịch, hoặc để trống nếu không rõ.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = state.locationNote,
            onValueChange = { onInventoryChange(null, null, null, null, null, it) },
            label = { Text("Vị trí trong tủ") },
            placeholder = { Text("Ngăn trên bên phải, hộp thứ 2…") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

> Đoạn date picker bạn có thể thêm sau bằng `DatePickerDialog` của Material3; ở đây mình chừa sẵn field.

---

# 2. Thiết kế JSON backup / import toàn bộ tủ thuốc

Giờ tới phần **backup/import JSON** cho app pro.

## 2.1. Cấu trúc JSON tổng

Đề xuất file JSON như sau:

```json
{
  "version": 1,
  "exportedAt": "2025-12-08T12:00:00Z",
  "cabinets": [ ... ],
  "members": [ ... ],
  "groups": [ ... ],
  "drugMonographs": [ ... ],
  "medicines": [ ... ],
  "inventoryItems": [ ... ],
  "usageLogs": [ ... ]
}
```

### Ví dụ chi tiết cho từng phần

```json
{
  "version": 1,
  "exportedAt": "2025-12-08T12:00:00Z",
  "cabinets": [
    { "id": 1, "name": "Nhà chính", "description": "", "isDefault": true, "sortOrder": 0 },
    { "id": 2, "name": "Túi du lịch", "description": "", "isDefault": false, "sortOrder": 1 }
  ],
  "members": [
    { "id": 1, "name": "Bố", "yearOfBirth": 1970, "weightKg": 70.0, "notes": "", "hasLiverIssue": false, "hasKidneyIssue": false },
    { "id": 2, "name": "Mẹ", "yearOfBirth": 1975, "weightKg": 55.0, "notes": "", "hasLiverIssue": false, "hasKidneyIssue": false }
  ],
  "groups": [
    { "id": "pain_fever", "label": "Hạ sốt – Giảm đau", "iconKey": "pill", "colorKey": "teal" }
  ],
  "drugMonographs": [
    {
      "id": 1,
      "activeIngredient": "Paracetamol",
      "therapeuticClass": "Hạ sốt – Giảm đau",
      "indicationsSummary": "...",
      "safetySummary": "...",
      "commonSideEffects": "...",
      "specialWarnings": "...",
      "tags": "Sốt;Đau đầu;Đau cơ"
    }
  ],
  "medicines": [
    {
      "id": 1,
      "name": "Paracetamol 500mg Hapacol",
      "brandName": "Hapacol 500",
      "form": "Viên nén",
      "strength": "500mg",
      "groupId": "pain_fever",
      "monographId": 1,
      "isPrescription": false,
      "isForChildren": false,
      "notes": ""
    }
  ],
  "inventoryItems": [
    {
      "id": 1,
      "medicineId": 1,
      "cabinetId": 1,
      "ownerMemberId": null,
      "quantity": 16.0,
      "unit": "viên",
      "expiryDate": "2026-10-01",
      "locationNote": "Tủ phòng khách, ngăn trên"
    }
  ],
  "usageLogs": [
    {
      "id": 1,
      "medicineId": 1,
      "memberId": 2,
      "actionType": "TOOK_DOSE",
      "amount": 2.0,
      "unit": "viên",
      "at": "2025-12-01T08:30:00",
      "notes": "Uống hạ sốt"
    }
  ]
}
```

> Vì đây chủ yếu là backup cho **cùng 1 app**, bạn có thể giữ nguyên `id`, hoặc khi import thì remap; dưới đây mình gợi ý cách import an toàn hơn.

---

## 2.2. Data class cho JSON export/import

Nếu bạn dùng **kotlinx.serialization**:

```kotlin
@Serializable
data class BackupFile(
    val version: Int,
    val exportedAt: String,
    val cabinets: List<CabinetEntity>,
    val members: List<MemberEntity>,
    val groups: List<MedicineGroupEntity>,
    val drugMonographs: List<DrugMonographEntity>,
    val medicines: List<MedicineEntity>,
    val inventoryItems: List<InventoryItemEntity>,
    val usageLogs: List<UsageLogEntity>
)
```

Vì `Room entity` đã có đầy đủ trường, bạn có thể dùng trực tiếp (chỉ cần thêm `@Serializable` vào entity hoặc tạo DTO tương ứng nếu muốn tách tầng).

---

## 2.3. Hàm export JSON (skeleton)

```kotlin
class BackupRepository(
    private val db: AppDatabase,
    private val json: Json // kotlinx.serialization Json
) {

    suspend fun exportAll(): String = withContext(Dispatchers.IO) {
        val cabinets = db.cabinetDao().getAllOnce()
        val members = db.memberDao().getAllOnce()
        val groups = db.medicineGroupDao().getAllOnce()
        val monographs = db.drugMonographDao().getAllOnce()
        val medicines = db.medicineDao().getAllOnce()
        val inventory = db.inventoryDao().getAllOnce()
        val logs = db.usageLogDao().getAllOnce()

        val backup = BackupFile(
            version = 1,
            exportedAt = OffsetDateTime.now().toString(),
            cabinets = cabinets,
            members = members,
            groups = groups,
            drugMonographs = monographs,
            medicines = medicines,
            inventoryItems = inventory,
            usageLogs = logs
        )

        json.encodeToString(BackupFile.serializer(), backup)
    }
}
```

Bạn cần thêm **DAO đơn giản** cho `getAllOnce()`:

```kotlin
@Dao
interface CabinetDao {
    @Query("SELECT * FROM cabinets")
    suspend fun getAllOnce(): List<CabinetEntity>
}

@Dao
interface MemberDao {
    @Query("SELECT * FROM members")
    suspend fun getAllOnce(): List<MemberEntity>
}

// tương tự cho medicine_groups, drug_monographs, medicines, inventory_items, usage_logs
```

---

## 2.4. Hàm import JSON (skeleton + remap id)

Cách **an toàn** nhất khi import vào DB trống:

1. Parse `BackupFile`
2. Insert `cabinets`, `members`, `groups`, `monographs` – để Room tạo ID mới.
3. Lưu map `oldId → newId` cho `cabinet`, `member`, `monograph`, `medicine`.
4. Khi insert `medicines`, `inventoryItems`, `usageLogs` dùng ID mới.

Skeleton:

```kotlin
suspend fun importAll(jsonString: String) = withContext(Dispatchers.IO) {
    val backup = json.decodeFromString(BackupFile.serializer(), jsonString)

    db.withTransaction {
        // 1. Clear current data (tuỳ bạn có cho ghi đè hay merge)
        db.clearAllTables()

        // 2. Insert cabinets
        val cabinetIdMap = mutableMapOf<Long, Long>()
        backup.cabinets.forEach { old ->
            val newId = db.cabinetDao().insert(
                old.copy(id = 0) // cho Room tự generate
            )
            cabinetIdMap[old.id] = newId
        }

        // 3. Insert members
        val memberIdMap = mutableMapOf<Long, Long>()
        backup.members.forEach { old ->
            val newId = db.memberDao().insert(
                old.copy(id = 0)
            )
            memberIdMap[old.id] = newId
        }

        // 4. Insert groups (string id => giữ nguyên)
        backup.groups.forEach { group ->
            db.medicineGroupDao().insert(group)
        }

        // 5. Insert monographs
        val monoIdMap = mutableMapOf<Long, Long>()
        backup.drugMonographs.forEach { old ->
            val newId = db.drugMonographDao().insert(
                old.copy(id = 0)
            )
            monoIdMap[old.id] = newId
        }

        // 6. Insert medicines (map groupId & monographId)
        val medIdMap = mutableMapOf<Long, Long>()
        backup.medicines.forEach { old ->
            val newMonographId = old.monographId?.let { monoIdMap[it] }
            val newMedId = db.medicineDao().upsertMedicine(
                old.copy(
                    id = 0,
                    monographId = newMonographId
                )
            )
            medIdMap[old.id] = newMedId
        }

        // 7. Insert inventory items
        backup.inventoryItems.forEach { old ->
            val newMedId = medIdMap[old.medicineId] ?: return@forEach
            val newCabinetId = cabinetIdMap[old.cabinetId] ?: return@forEach
            val newOwnerId = old.ownerMemberId?.let { memberIdMap[it] }

            db.inventoryDao().insert(
                old.copy(
                    id = 0,
                    medicineId = newMedId,
                    cabinetId = newCabinetId,
                    ownerMemberId = newOwnerId
                )
            )
        }

        // 8. Insert usage logs (không bắt buộc, có thể bỏ nếu muốn sạch)
        backup.usageLogs.forEach { old ->
            val newMedId = medIdMap[old.medicineId] ?: return@forEach
            val newMemberId = old.memberId?.let { memberIdMap[it] }

            db.usageLogDao().insert(
                old.copy(
                    id = 0,
                    medicineId = newMedId,
                    memberId = newMemberId
                )
            )
        }
    }
}
```

> Nếu bạn chỉ muốn backup **cho chính thiết bị đó**, không cần remap phức tạp: có thể import y nguyên ID (sau khi clear DB). Nhưng cách trên giúp sau này linh hoạt hơn.

---

Ok, bỏ backup/restore sang một bên nhé, giờ mình làm **History tab xịn** cho app Tủ thuốc 🧪📊

Mình sẽ cho bạn:

1. **DAO + Repository cho History** (dựa trên `UsageLogEntity` + tồn kho)
2. **HistoryViewModel** với range 7/30/90 ngày
3. **HistoryScreen UI**: overview + trending + hạn dùng + timeline

Bạn có thể copy từng phần vào project và ráp lại.

---

## 1. DAO cho History: tổng quan, top thuốc, top người, hạn dùng, timeline

### 1.1. UsageLogDao – tổng hợp dùng thuốc

Thêm vào `UsageLogDao` (hoặc file riêng):

```kotlin
@Dao
interface UsageLogDao {

    @Insert
    suspend fun insert(log: UsageLogEntity)

    // Tổng quan dùng thuốc từ 1 thời điểm
    @Query("""
        SELECT 
            COUNT(*) AS totalDoses,
            COUNT(DISTINCT DATE(at)) AS activeDays,
            COUNT(DISTINCT medicineId) AS medicineCount,
            COUNT(DISTINCT COALESCE(memberId, -1)) AS memberCount
        FROM usage_logs
        WHERE actionType = 'TOOK_DOSE'
          AND at >= :fromIso
    """)
    fun getUsageOverviewSince(fromIso: String): Flow<UsageOverviewRow?>

    // Top thuốc dùng nhiều nhất
    @Query("""
        SELECT m.name AS medicineName,
               COUNT(*) AS timesUsed
        FROM usage_logs u
        JOIN medicines m ON m.id = u.medicineId
        WHERE u.actionType = 'TOOK_DOSE'
          AND u.at >= :fromIso
        GROUP BY u.medicineId
        ORDER BY timesUsed DESC, medicineName
        LIMIT :limit
    """)
    fun getTopUsedMedicinesSince(fromIso: String, limit: Int): Flow<List<TopUsedMedicineRow>>

    // Top thành viên dùng thuốc nhiều nhất
    @Query("""
        SELECT COALESCE(mem.name, 'Cả nhà') AS memberName,
               COUNT(*) AS timesUsed
        FROM usage_logs u
        LEFT JOIN members mem ON mem.id = u.memberId
        WHERE u.actionType = 'TOOK_DOSE'
          AND u.at >= :fromIso
        GROUP BY COALESCE(mem.name, 'Cả nhà')
        ORDER BY timesUsed DESC, memberName
        LIMIT :limit
    """)
    fun getTopMembersSince(fromIso: String, limit: Int): Flow<List<TopMemberRow>>

    // Timeline hoạt động gần đây (mọi loại action)
    @Query("""
        SELECT u.id AS logId,
               u.actionType AS actionType,
               u.at AS at,
               u.amount AS amount,
               u.unit AS unit,
               u.notes AS notes,
               m.name AS medicineName,
               mem.name AS memberName
        FROM usage_logs u
        LEFT JOIN medicines m ON m.id = u.medicineId
        LEFT JOIN members mem ON mem.id = u.memberId
        ORDER BY u.at DESC
        LIMIT :limit
    """)
    fun getRecentActivities(limit: Int): Flow<List<RecentActivityRow>>
}

// Row models

data class UsageOverviewRow(
    val totalDoses: Int,
    val activeDays: Int,
    val medicineCount: Int,
    val memberCount: Int
)

data class TopUsedMedicineRow(
    val medicineName: String,
    val timesUsed: Int
)

data class TopMemberRow(
    val memberName: String,
    val timesUsed: Int
)

data class RecentActivityRow(
    val logId: Long,
    val actionType: UsageActionType,
    val at: String,          // ISO LocalDateTime string
    val amount: Float?,
    val unit: String?,
    val notes: String?,
    val medicineName: String?,
    val memberName: String?
)
```

---

### 1.2. InventoryDao – thuốc sắp hết hạn

Thêm DAO mới (hoặc gộp vào `MedicineDao` nếu bạn muốn):

```kotlin
@Dao
interface InventoryDao {

    @Query("""
        SELECT i.id AS inventoryId,
               m.name AS medicineName,
               i.expiryDate AS expiryDate,
               i.quantity AS quantity,
               i.unit AS unit,
               c.name AS cabinetName
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        JOIN cabinets c ON c.id = i.cabinetId
        WHERE i.expiryDate IS NOT NULL
          AND i.expiryDate <= :toDate
        ORDER BY i.expiryDate
        LIMIT :limit
    """)
    fun getExpiringSoon(
        toDate: String, // "YYYY-MM-DD"
        limit: Int
    ): Flow<List<ExpiringItemRow>>
}

data class ExpiringItemRow(
    val inventoryId: Long,
    val medicineName: String,
    val expiryDate: LocalDate?,
    val quantity: Float,
    val unit: String,
    val cabinetName: String
)
```

> Ở đây mình chọn: **“sắp hết hạn” = từ hôm nay đến +60 ngày, hạn chế 20 item**. ViewModel sẽ tính `toDate`.

---

## 2. HistoryRepository – gom logic cho ViewModel

Tạo `HistoryRepository.kt`:

```kotlin
enum class HistoryRange(val days: Long, val label: String) {
    LAST_7_DAYS(7, "7 ngày"),
    LAST_30_DAYS(30, "30 ngày"),
    LAST_90_DAYS(90, "90 ngày")
}

data class HistoryOverview(
    val totalDoses: Int,
    val activeDays: Int,
    val medicineCount: Int,
    val memberCount: Int
)

data class TopMedicineUsage(
    val name: String,
    val times: Int
)

data class TopMemberUsage(
    val name: String,
    val times: Int
)

data class UpcomingExpiry(
    val medicineName: String,
    val expiryDate: LocalDate?,
    val quantityDisplay: String,
    val cabinetName: String
)

data class HistoryActivity(
    val id: Long,
    val actionType: UsageActionType,
    val at: LocalDateTime,
    val medicineName: String?,
    val memberName: String?,
    val notes: String?,
    val amountDisplay: String?
)

interface HistoryRepository {
    fun getOverview(range: HistoryRange): Flow<HistoryOverview?>
    fun getTopMedicines(range: HistoryRange, limit: Int = 5): Flow<List<TopMedicineUsage>>
    fun getTopMembers(range: HistoryRange, limit: Int = 5): Flow<List<TopMemberUsage>>
    fun getUpcomingExpiries(daysAhead: Long = 60, limit: Int = 20): Flow<List<UpcomingExpiry>>
    fun getRecentActivities(limit: Int = 20): Flow<List<HistoryActivity>>
}
```

Implementation:

```kotlin
class HistoryRepositoryImpl @Inject constructor(
    private val usageLogDao: UsageLogDao,
    private val inventoryDao: InventoryDao
) : HistoryRepository {

    override fun getOverview(range: HistoryRange): Flow<HistoryOverview?> {
        val fromIso = LocalDateTime.now().minusDays(range.days).toString()
        return usageLogDao.getUsageOverviewSince(fromIso)
            .map { row ->
                row?.let {
                    HistoryOverview(
                        totalDoses = it.totalDoses,
                        activeDays = it.activeDays,
                        medicineCount = it.medicineCount,
                        memberCount = it.memberCount
                    )
                }
            }
    }

    override fun getTopMedicines(range: HistoryRange, limit: Int): Flow<List<TopMedicineUsage>> {
        val fromIso = LocalDateTime.now().minusDays(range.days).toString()
        return usageLogDao.getTopUsedMedicinesSince(fromIso, limit)
            .map { list ->
                list.map { TopMedicineUsage(it.medicineName, it.timesUsed) }
            }
    }

    override fun getTopMembers(range: HistoryRange, limit: Int): Flow<List<TopMemberUsage>> {
        val fromIso = LocalDateTime.now().minusDays(range.days).toString()
        return usageLogDao.getTopMembersSince(fromIso, limit)
            .map { list ->
                list.map { TopMemberUsage(it.memberName, it.timesUsed) }
            }
    }

    override fun getUpcomingExpiries(daysAhead: Long, limit: Int): Flow<List<UpcomingExpiry>> {
        val toDate = LocalDate.now().plusDays(daysAhead).toString()
        return inventoryDao.getExpiringSoon(toDate, limit)
            .map { list ->
                list.map {
                    UpcomingExpiry(
                        medicineName = it.medicineName,
                        expiryDate = it.expiryDate,
                        quantityDisplay = "${it.quantity.toInt()} ${it.unit}",
                        cabinetName = it.cabinetName
                    )
                }
            }
    }

    override fun getRecentActivities(limit: Int): Flow<List<HistoryActivity>> {
        return usageLogDao.getRecentActivities(limit)
            .map { list ->
                list.map { row ->
                    val at = LocalDateTime.parse(row.at)
                    val amountDisplay = row.amount?.let { amount ->
                        val unit = row.unit ?: ""
                        "$amount $unit".trim()
                    }
                    HistoryActivity(
                        id = row.logId,
                        actionType = row.actionType,
                        at = at,
                        medicineName = row.medicineName,
                        memberName = row.memberName,
                        notes = row.notes,
                        amountDisplay = amountDisplay
                    )
                }
            }
    }
}
```

---

## 3. HistoryViewModel – gộp tất cả, đổi range 7/30/90

```kotlin
data class HistoryUiState(
    val selectedRange: HistoryRange = HistoryRange.LAST_7_DAYS,
    val overview: HistoryOverview? = null,
    val topMedicines: List<TopMedicineUsage> = emptyList(),
    val topMembers: List<TopMemberUsage> = emptyList(),
    val upcomingExpiries: List<UpcomingExpiry> = emptyList(),
    val recentActivities: List<HistoryActivity> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val selectedRange = MutableStateFlow(HistoryRange.LAST_7_DAYS)

    private val overviewFlow = selectedRange.flatMapLatest { range ->
        historyRepository.getOverview(range)
    }

    private val topMedicinesFlow = selectedRange.flatMapLatest { range ->
        historyRepository.getTopMedicines(range)
    }

    private val topMembersFlow = selectedRange.flatMapLatest { range ->
        historyRepository.getTopMembers(range)
    }

    private val upcomingExpiriesFlow = historyRepository.getUpcomingExpiries()
    private val recentActivitiesFlow = historyRepository.getRecentActivities()

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state

    init {
        viewModelScope.launch {
            combine(
                selectedRange,
                overviewFlow,
                topMedicinesFlow,
                topMembersFlow,
                upcomingExpiriesFlow,
                recentActivitiesFlow
            ) { range, overview, topMeds, topMembers, expiries, activities ->
                HistoryUiState(
                    selectedRange = range,
                    overview = overview,
                    topMedicines = topMeds,
                    topMembers = topMembers,
                    upcomingExpiries = expiries,
                    recentActivities = activities,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun onRangeSelected(range: HistoryRange) {
        selectedRange.value = range
        _state.update { it.copy(isLoading = true) }
    }
}
```

---

## 4. HistoryScreen – UI tối ưu: gọn, pro, nhiều thông tin

Giờ là phần “mặt tiền” 😎

**Ý tưởng layout:**

1. **Range chips**: `7 ngày – 30 ngày – 90 ngày`
2. Card **Tổng quan** (doses, ngày dùng, số thuốc, số người)
3. Card **Top thuốc dùng nhiều nhất**
4. Card **Top thành viên dùng thuốc nhiều**
5. Card **Thuốc sắp hết hạn**
6. Card **Hoạt động gần đây** (timeline)

### 4.1. HistoryScreen Composable

```kotlin
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lịch sử & xu hướng") })
        }
    ) { innerPadding ->
        if (state.isLoading && state.overview == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            HistoryContent(
                state = state,
                onRangeSelected = viewModel::onRangeSelected,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun HistoryContent(
    state: HistoryUiState,
    onRangeSelected: (HistoryRange) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RangeChips(
                selected = state.selectedRange,
                onRangeSelected = onRangeSelected
            )
        }

        item {
            OverviewCard(state.overview, state.selectedRange)
        }

        if (state.topMedicines.isNotEmpty()) {
            item { TopMedicinesCard(state.topMedicines) }
        }

        if (state.topMembers.isNotEmpty()) {
            item { TopMembersCard(state.topMembers) }
        }

        if (state.upcomingExpiries.isNotEmpty()) {
            item { UpcomingExpiriesCard(state.upcomingExpiries) }
        }

        if (state.recentActivities.isNotEmpty()) {
            item { RecentActivitiesCard(state.recentActivities) }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
```

---

### 4.2. Range chips (7/30/90 ngày)

```kotlin
@Composable
private fun RangeChips(
    selected: HistoryRange,
    onRangeSelected: (HistoryRange) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HistoryRange.values().forEach { range ->
            FilterChip(
                selected = selected == range,
                onClick = { onRangeSelected(range) },
                label = { Text(range.label) }
            )
        }
    }
}
```

---

### 4.3. Overview card

```kotlin
@Composable
private fun OverviewCard(
    overview: HistoryOverview?,
    range: HistoryRange
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tổng quan ${range.label.toLowerCase()}",
                style = MaterialTheme.typography.titleMedium
            )

            if (overview == null) {
                Text(
                    text = "Chưa có dữ liệu dùng thuốc trong khoảng này.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OverviewStat(
                        label = "Lần dùng",
                        value = overview.totalDoses.toString()
                    )
                    OverviewStat(
                        label = "Ngày có dùng",
                        value = overview.activeDays.toString()
                    )
                    OverviewStat(
                        label = "Thuốc",
                        value = overview.medicineCount.toString()
                    )
                    OverviewStat(
                        label = "Thành viên",
                        value = overview.memberCount.toString()
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
```

---

### 4.4. Top thuốc dùng nhiều nhất

```kotlin
@Composable
private fun TopMedicinesCard(
    top: List<TopMedicineUsage>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Thuốc dùng nhiều nhất", style = MaterialTheme.typography.titleMedium)

            top.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row {
                        Text(
                            text = "${index + 1}. ",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "${item.times} lần",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
```

---

### 4.5. Top thành viên dùng thuốc

```kotlin
@Composable
private fun TopMembersCard(
    top: List<TopMemberUsage>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Ai dùng thuốc nhiều nhất", style = MaterialTheme.typography.titleMedium)

            top.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.name, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${item.times} lần",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
```

---

### 4.6. Thuốc sắp hết hạn

```kotlin
@Composable
private fun UpcomingExpiriesCard(
    list: List<UpcomingExpiry>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Thuốc sắp hết hạn", style = MaterialTheme.typography.titleMedium)

            list.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(item.medicineName, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "HSD: ${item.expiryDate ?: "Không rõ"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.quantityDisplay} · ${item.cabinetName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Chỉ hiện các thuốc hết hạn trong khoảng 60 ngày tới.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

---

### 4.7. Hoạt động gần đây (timeline)

```kotlin
@Composable
private fun RecentActivitiesCard(
    activities: List<HistoryActivity>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Hoạt động gần đây", style = MaterialTheme.typography.titleMedium)

            activities.forEach { act ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    // Cột trái: chấm & line
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    // Nội dung
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatActivityTitle(act),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = formatActivitySubtitle(act),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun formatActivityTitle(act: HistoryActivity): String {
    val who = act.memberName ?: "Cả nhà"
    val med = act.medicineName ?: "Thuốc"
    return when (act.actionType) {
        UsageActionType.TOOK_DOSE ->
            "$who đã dùng $med" + (act.amountDisplay?.let { " ($it)" } ?: "")
        UsageActionType.ADDED_STOCK ->
            "Thêm vào tủ: $med" + (act.amountDisplay?.let { " (+$it)" } ?: "")
        UsageActionType.REMOVED_EXPIRED ->
            "Loại bỏ thuốc hết hạn: $med"
        UsageActionType.EDITED_INFO ->
            "Cập nhật thông tin: $med"
    }
}

private fun formatActivitySubtitle(act: HistoryActivity): String {
    // Ở đây bạn có thể format LocalDateTime đẹp hơn, tạm dùng toString()
    val time = act.at.toString().replace('T', ' ')
    return act.notes?.takeIf { it.isNotBlank() }?.let { "$time · $it" } ?: time
}
```

---

Vậy là History tab:

* Gọn, **không quá màu mè** nhưng rất đầy đủ thông tin thực tế.
* Thay vì chỉ log log, bạn có:

  * Tổng quan dùng thuốc theo thời gian
  * Top thuốc / top thành viên
  * Danh sách thuốc sắp hết hạn
  * Timeline hoạt động gần đây

Nếu bạn muốn vòng tiếp theo, mình có thể:
Ok, nâng cấp History tab thành “nhật ký tủ thuốc có chart” luôn nha 😎
Mình làm cả **chart dùng thuốc theo ngày** *và* **chỉnh lại text tiếng Việt cho mềm, thân thiện**.

---

## 1. Thêm dữ liệu “dùng thuốc theo ngày”

### 1.1. `UsageLogDao` – query số lần dùng theo ngày

Thêm vào `UsageLogDao`:

```kotlin
data class DailyUsageRow(
    val date: String,   // "2025-12-01"
    val count: Int
)

@Dao
interface UsageLogDao {
    // ... các hàm cũ

    @Query("""
        SELECT DATE(at) AS date,
               COUNT(*) AS count
        FROM usage_logs
        WHERE actionType = 'TOOK_DOSE'
          AND at >= :fromIso
        GROUP BY DATE(at)
        ORDER BY DATE(at)
    """)
    fun getDailyUsageSince(fromIso: String): Flow<List<DailyUsageRow>>
}
```

---

## 2. HistoryRepository – thêm `dailyUsage`

### 2.1. Model mới

```kotlin
data class UsagePerDay(
    val date: LocalDate,
    val count: Int
)
```

### 2.2. Interface thêm hàm

```kotlin
interface HistoryRepository {
    fun getOverview(range: HistoryRange): Flow<HistoryOverview?>
    fun getTopMedicines(range: HistoryRange, limit: Int = 5): Flow<List<TopMedicineUsage>>
    fun getTopMembers(range: HistoryRange, limit: Int = 5): Flow<List<TopMemberUsage>>
    fun getUpcomingExpiries(daysAhead: Long = 60, limit: Int = 20): Flow<List<UpcomingExpiry>>
    fun getRecentActivities(limit: Int = 20): Flow<List<HistoryActivity>>

    // NEW
    fun getDailyUsage(range: HistoryRange): Flow<List<UsagePerDay>>
}
```

### 2.3. Implementation

```kotlin
class HistoryRepositoryImpl @Inject constructor(
    private val usageLogDao: UsageLogDao,
    private val inventoryDao: InventoryDao
) : HistoryRepository {

    // ... các hàm cũ

    override fun getDailyUsage(range: HistoryRange): Flow<List<UsagePerDay>> {
        val fromIso = LocalDateTime.now().minusDays(range.days).toString()
        return usageLogDao.getDailyUsageSince(fromIso)
            .map { list ->
                list.mapNotNull { row ->
                    runCatching {
                        UsagePerDay(
                            date = LocalDate.parse(row.date),
                            count = row.count
                        )
                    }.getOrNull()
                }
            }
    }
}
```

---

## 3. HistoryViewModel – thêm `dailyUsage` + tweak range label

### 3.1. Cho label dễ đọc hơn

```kotlin
enum class HistoryRange(val days: Long, val label: String) {
    LAST_7_DAYS(7, "7 ngày qua"),
    LAST_30_DAYS(30, "30 ngày qua"),
    LAST_90_DAYS(90, "90 ngày qua")
}
```

### 3.2. Mở rộng `HistoryUiState`

```kotlin
data class HistoryUiState(
    val selectedRange: HistoryRange = HistoryRange.LAST_7_DAYS,
    val overview: HistoryOverview? = null,
    val topMedicines: List<TopMedicineUsage> = emptyList(),
    val topMembers: List<TopMemberUsage> = emptyList(),
    val upcomingExpiries: List<UpcomingExpiry> = emptyList(),
    val recentActivities: List<HistoryActivity> = emptyList(),
    val dailyUsage: List<UsagePerDay> = emptyList(),    // NEW
    val isLoading: Boolean = true
)
```

### 3.3. Kết hợp thêm flow cho dailyUsage

```kotlin
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val selectedRange = MutableStateFlow(HistoryRange.LAST_7_DAYS)

    private val overviewFlow = selectedRange.flatMapLatest { range ->
        historyRepository.getOverview(range)
    }

    private val topMedicinesFlow = selectedRange.flatMapLatest { range ->
        historyRepository.getTopMedicines(range)
    }

    private val topMembersFlow = selectedRange.flatMapLatest { range ->
        historyRepository.getTopMembers(range)
    }

    private val dailyUsageFlow = selectedRange.flatMapLatest { range ->   // NEW
        historyRepository.getDailyUsage(range)
    }

    private val upcomingExpiriesFlow = historyRepository.getUpcomingExpiries()
    private val recentActivitiesFlow = historyRepository.getRecentActivities()

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state

    init {
        viewModelScope.launch {
            combine(
                selectedRange,
                overviewFlow,
                topMedicinesFlow,
                topMembersFlow,
                dailyUsageFlow,
                upcomingExpiriesFlow,
                recentActivitiesFlow
            ) { range, overview, topMeds, topMembers, daily, expiries, activities ->
                HistoryUiState(
                    selectedRange = range,
                    overview = overview,
                    topMedicines = topMeds,
                    topMembers = topMembers,
                    dailyUsage = daily,
                    upcomingExpiries = expiries,
                    recentActivities = activities,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun onRangeSelected(range: HistoryRange) {
        selectedRange.value = range
        _state.update { it.copy(isLoading = true) }
    }
}
```

---

## 4. HistoryScreen – thêm chart + chỉnh text “ngọt” hơn

### 4.1. Header & range chips

Thay `TopAppBar` bằng:

```kotlin
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nhật ký tủ thuốc") }   // dịu hơn
            )
        }
    ) { innerPadding ->
        // như cũ...
    }
}
```

`RangeChips` giữ nguyên logic, chỉ hưởng label mới:

```kotlin
@Composable
private fun RangeChips(
    selected: HistoryRange,
    onRangeSelected: (HistoryRange) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HistoryRange.values().forEach { range ->
            FilterChip(
                selected = selected == range,
                onClick = { onRangeSelected(range) },
                label = { Text(range.label) } // "7 ngày qua", "30 ngày qua"…
            )
        }
    }
}
```

### 4.2. Content – thêm card chart ngay sau Overview

```kotlin
@Composable
private fun HistoryContent(
    state: HistoryUiState,
    onRangeSelected: (HistoryRange) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RangeChips(
                selected = state.selectedRange,
                onRangeSelected = onRangeSelected
            )
        }

        item {
            OverviewCard(state.overview, state.selectedRange)
        }

        // NEW: biểu đồ dùng thuốc theo ngày
        item {
            DailyUsageChartCard(
                dailyUsage = state.dailyUsage,
                range = state.selectedRange
            )
        }

        if (state.topMedicines.isNotEmpty()) {
            item { TopMedicinesCard(state.topMedicines) }
        }

        if (state.topMembers.isNotEmpty()) {
            item { TopMembersCard(state.topMembers) }
        }

        if (state.upcomingExpiries.isNotEmpty()) {
            item { UpcomingExpiriesCard(state.upcomingExpiries) }
        }

        if (state.recentActivities.isNotEmpty()) {
            item { RecentActivitiesCard(state.recentActivities) }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
```

---

## 5. Card chart: `DailyUsageChartCard`

Không xài thư viện ngoài, vẽ **bar chart đơn giản** bằng layout: mỗi cột là 1 ngày, chiều cao tỉ lệ theo `maxCount`.

```kotlin
private val dayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

@Composable
private fun DailyUsageChartCard(
    dailyUsage: List<UsagePerDay>,
    range: HistoryRange
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Biểu đồ dùng thuốc theo ngày",
                style = MaterialTheme.typography.titleMedium
            )

            if (dailyUsage.isEmpty()) {
                Text(
                    text = "Chưa có ngày nào ghi nhận dùng thuốc trong ${range.label.lowercase()}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            val maxCount = dailyUsage.maxOf { it.count }.coerceAtLeast(1)
            val startDate = dailyUsage.first().date
            val endDate = dailyUsage.last().date

            Text(
                text = "Từ ${startDate.format(dayFormatter)} đến ${endDate.format(dayFormatter)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Thanh bar, có thể scroll ngang nếu nhiều ngày
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.Bottom
            ) {
                dailyUsage.forEach { day ->
                    val fraction = day.count.toFloat() / maxCount.toFloat()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(28.dp)
                            .padding(horizontal = 2.dp)
                    ) {
                        // Text số lần (nhỏ)
                        Text(
                            text = day.count.toString(),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Nhãn ngày đơn giản: chỉ hiển thị 1–2 số cuối cho gọn
                        Text(
                            text = day.date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Cột cao hơn = ngày dùng thuốc nhiều hơn.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

> Đây là chart “thật” nhưng không phụ thuộc thư viện ngoài: dễ debug, nhẹ, phù hợp app offline/local như app của bạn.

---

## 6. Chỉnh lại text trong các card cho “ngọt” hơn

### 6.1. OverviewCard

```kotlin
@Composable
private fun OverviewCard(
    overview: HistoryOverview?,
    range: HistoryRange
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tổng quan ${range.label.lowercase()}",
                style = MaterialTheme.typography.titleMedium
            )

            if (overview == null) {
                Text(
                    text = "Hiện chưa có ghi nhận dùng thuốc trong khoảng thời gian này.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OverviewStat("Lần dùng", overview.totalDoses.toString())
                    OverviewStat("Ngày có ghi nhận", overview.activeDays.toString())
                    OverviewStat("Thuốc khác nhau", overview.medicineCount.toString())
                    OverviewStat("Thành viên", overview.memberCount.toString())
                }

                Text(
                    text = "Mỗi lần ghi nhận giúp bạn nhớ lại hành trình chăm sóc sức khoẻ của cả nhà.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
```

### 6.2. TopMedicinesCard

```kotlin
@Composable
private fun TopMedicinesCard(
    top: List<TopMedicineUsage>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Thuốc được dùng nhiều nhất", style = MaterialTheme.typography.titleMedium)

            top.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row {
                        Text(
                            text = "${index + 1}. ",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "${item.times} lần dùng",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Những thuốc này xuất hiện thường xuyên nhất trong nhật ký của bạn.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

### 6.3. TopMembersCard

```kotlin
@Composable
private fun TopMembersCard(
    top: List<TopMemberUsage>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Ai dùng thuốc nhiều nhất", style = MaterialTheme.typography.titleMedium)

            top.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.name, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${item.times} lần dùng",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Giúp bạn tinh chỉnh thói quen dùng thuốc cho từng thành viên.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

### 6.4. UpcomingExpiriesCard

```kotlin
@Composable
private fun UpcomingExpiriesCard(
    list: List<UpcomingExpiry>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Thuốc sắp hết hạn (60 ngày tới)", style = MaterialTheme.typography.titleMedium)

            list.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(item.medicineName, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "HSD: ${item.expiryDate ?: "Không rõ"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.quantityDisplay} · ${item.cabinetName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Bạn có thể kiểm tra lại và quyết định giữ hay loại bỏ những thuốc này.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

### 6.5. RecentActivitiesCard – copywriting mềm hơn

```kotlin
@Composable
private fun RecentActivitiesCard(
    activities: List<HistoryActivity>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Hoạt động gần đây trong tủ thuốc", style = MaterialTheme.typography.titleMedium)

            activities.forEach { act ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatActivityTitle(act),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = formatActivitySubtitle(act),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun formatActivityTitle(act: HistoryActivity): String {
    val who = act.memberName ?: "Cả nhà"
    val med = act.medicineName ?: "một loại thuốc"
    return when (act.actionType) {
        UsageActionType.TOOK_DOSE ->
            "$who đã dùng $med" + (act.amountDisplay?.let { " ($it)" } ?: "")
        UsageActionType.ADDED_STOCK ->
            "Bạn vừa thêm $med vào tủ" + (act.amountDisplay?.let { " (+$it)" } ?: "")
        UsageActionType.REMOVED_EXPIRED ->
            "Đã loại bỏ thuốc hết hạn: $med"
        UsageActionType.EDITED_INFO ->
            "Vừa cập nhật thông tin cho $med"
    }
}

private val timeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm dd/MM")

private fun formatActivitySubtitle(act: HistoryActivity): String {
    val time = act.at.format(timeFormatter)
    return act.notes?.takeIf { it.isNotBlank() }?.let { "$time · $it" } ?: time
}
```

---

Chuẩn luôn, để History “sống” thì phải quyết định rõ **những hành động nào sẽ được log** và log *như thế nào* chứ không chỉ “ghi đại vài dòng” 😄
Mình sẽ:

1. Thiết kế lại **bộ event chuẩn** cho `UsageLog`
2. Cập nhật **enum + query** cho thống nhất
3. Thêm **helper logger** (1 chỗ duy nhất để log)
4. Chỉ ra **chỗ nào trong app sẽ gọi** (Add thuốc, uống thuốc, chỉnh tồn kho, bỏ thuốc hết hạn, sửa thông tin)

---

## 1. Bộ event chuẩn cho UsageLog

Mục tiêu:

* History tab trả lời được 3 nhóm câu hỏi:

  1. **Gia đình đã dùng thuốc như thế nào?**
  2. **Tủ thuốc đã thay đổi như thế nào?** (thêm/bớt)
  3. **Thông tin thuốc có bị sửa đổi gì không?**

Đủ dùng nhưng không rườm rà, mình chốt bộ event:

```kotlin
enum class UsageActionType {
    DOSE_TAKEN,       // Ghi nhận "đã uống / đã dùng"
    STOCK_ADDED,      // Thêm tồn kho (mua thêm hộp mới...)
    STOCK_REMOVED,    // Bớt tồn kho (vứt bớt, cho bớt... không phải do hết hạn)
    STOCK_CORRECTED,  // Chỉnh lại tồn kho vì trước đó nhập sai
    EXPIRED_DISCARDED,// Loại bỏ thuốc hết hạn
    INFO_EDITED       // Chỉnh sửa thông tin thuốc (tên, hàm lượng, ghi chú...)
}
```

**Ý nghĩa & khi dùng:**

* `DOSE_TAKEN`
  ➜ Khi user bấm **“Đã dùng / Đã uống thuốc”** cho 1 thành viên.
  Dùng cho:

  * Biểu đồ số lần dùng thuốc theo ngày
  * Top thuốc, top thành viên

* `STOCK_ADDED`
  ➜ Khi **thêm mới tồn kho**:

  * AddMedicineFlow (thêm thuốc mới vào tủ)
  * Thêm thêm 1 hộp cùng loại (từ màn chi tiết hoặc group)

* `STOCK_REMOVED`
  ➜ Khi user **bớt tồn kho** (vd: bỏ đi vì hết muốn dùng, cho người khác…), **không phải hết hạn**.

* `STOCK_CORRECTED`
  ➜ Khi user **chỉnh lại số lượng** vì thấy nhập sai (nhập nhầm 60 viên thành 16 viên chẳng hạn).

* `EXPIRED_DISCARDED`
  ➜ Khi user dùng chức năng “Đã bỏ thuốc hết hạn” (từ danh sách thuốc sắp hết hạn, hoặc từ chi tiết thuốc).

* `INFO_EDITED`
  ➜ Khi user chỉnh sửa thông tin thuốc (tên, hàm lượng, ghi chú, nhóm…).

---

## 2. Cập nhật enum + query đã dùng trước đó

Bạn chỉ cần chỉnh **enum** và **string trong các query**.

### 2.1. Enum `UsageActionType`

```kotlin
enum class UsageActionType {
    DOSE_TAKEN,
    STOCK_ADDED,
    STOCK_REMOVED,
    STOCK_CORRECTED,
    EXPIRED_DISCARDED,
    INFO_EDITED
}
```

Converters cũ vẫn dùng được vì chỉ là `name()` / `valueOf()`.

### 2.2. Chỉnh các query đã dùng

Trong `UsageLogDao`:

* `getUsageOverviewSince`, `getTopUsedMedicinesSince`, `getTopMembersSince`, `getDailyUsageSince`
  **Đổi filter** từ `'TOOK_DOSE'` ➜ `'DOSE_TAKEN'`:

```sql
WHERE actionType = 'DOSE_TAKEN'
```

`getRecentActivities` không filter theo loại, nên không cần sửa.

History UI dùng `HistoryActivity.actionType` và switch-case, mình sẽ update ở phần dưới.

---

## 3. Helper logger: 1 nơi duy nhất để log UsageLog

Để sau này đỡ quên chỗ này chỗ kia, mình tạo **1 lớp chuyên lo log**: `MedicineUsageLogger`.

### 3.1. Bổ sung vài hàm dao cho inventory

Trong `InventoryDao` (đã có `getExpiringSoon`), thêm:

```kotlin
@Dao
interface InventoryDao {

    // ... getExpiringSoon như trước

    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getById(id: Long): InventoryItemEntity?

    @Update
    suspend fun update(item: InventoryItemEntity)
}
```

> Chút nữa khi uống thuốc / bỏ hết hạn mình sẽ dùng `getById` để trừ số lượng.

---

### 3.2. MedicineUsageLogger.kt

```kotlin
class MedicineUsageLogger @Inject constructor(
    private val usageLogDao: UsageLogDao,
    private val inventoryDao: InventoryDao,
    private val medicineDao: MedicineDao,
    private val db: AppDatabase
) {

    /**
     * Ghi nhận 1 lần "đã dùng thuốc":
     * - Trừ số lượng ở 1 inventory item (nếu có inventoryId & amount)
     * - Tạo log DOSE_TAKEN
     */
    suspend fun logDoseTaken(
        medicineId: Long,
        memberId: Long?,
        inventoryId: Long?,
        amount: Float?,
        unit: String?,
        note: String? = null
    ) {
        db.withTransaction {
            if (inventoryId != null && amount != null && amount > 0f) {
                val item = inventoryDao.getById(inventoryId)
                if (item != null) {
                    val newQty = (item.quantity - amount).coerceAtLeast(0f)
                    inventoryDao.update(item.copy(quantity = newQty))
                }
            }

            usageLogDao.insert(
                UsageLogEntity(
                    id = 0,
                    medicineId = medicineId,
                    memberId = memberId,
                    actionType = UsageActionType.DOSE_TAKEN,
                    amount = amount,
                    unit = unit,
                    at = LocalDateTime.now(),
                    notes = note
                )
            )
        }
    }

    /**
     * Log thêm tồn kho (không trừ gì, chỉ ghi nhận sự kiện).
     * Thường gọi sau khi đã tạo InventoryItem ở AddMedicineFlow hoặc "thêm hộp mới".
     */
    suspend fun logStockAdded(
        medicineId: Long,
        memberId: Long?,
        amount: Float?,
        unit: String?,
        note: String? = null
    ) {
        usageLogDao.insert(
            UsageLogEntity(
                id = 0,
                medicineId = medicineId,
                memberId = memberId,
                actionType = UsageActionType.STOCK_ADDED,
                amount = amount,
                unit = unit,
                at = LocalDateTime.now(),
                notes = note
            )
        )
    }

    /**
     * Log loại bỏ thuốc hết hạn:
     * - Đặt số lượng tồn kho về 0 (hoặc xoá item tuỳ bạn)
     * - Tạo log EXPIRED_DISCARDED với số lượng đã bỏ
     */
    suspend fun logExpiredDiscarded(
        inventoryId: Long,
        memberId: Long? = null,
        note: String? = "Bỏ thuốc vì hết hạn"
    ) {
        db.withTransaction {
            val item = inventoryDao.getById(inventoryId) ?: return@withTransaction
            // lấy medicineId để log
            val medId = item.medicineId
            val qty = item.quantity
            val unit = item.unit

            // Cho đơn giản: đặt về 0 (không xoá record)
            inventoryDao.update(item.copy(quantity = 0f))

            usageLogDao.insert(
                UsageLogEntity(
                    id = 0,
                    medicineId = medId,
                    memberId = memberId,
                    actionType = UsageActionType.EXPIRED_DISCARDED,
                    amount = qty,
                    unit = unit,
                    at = LocalDateTime.now(),
                    notes = note
                )
            )
        }
    }

    /**
     * Log chỉnh tồn kho "điều chỉnh cho đúng" (không phải vì uống, không phải vì hết hạn).
     * delta > 0: thêm lên
     * delta < 0: bớt xuống
     */
    suspend fun logStockCorrected(
        inventoryId: Long,
        delta: Float,
        note: String? = "Điều chỉnh số lượng cho đúng"
    ) {
        if (delta == 0f) return

        db.withTransaction {
            val item = inventoryDao.getById(inventoryId) ?: return@withTransaction
            val medId = item.medicineId
            val newQty = (item.quantity + delta).coerceAtLeast(0f)
            inventoryDao.update(item.copy(quantity = newQty))

            usageLogDao.insert(
                UsageLogEntity(
                    id = 0,
                    medicineId = medId,
                    memberId = null,
                    actionType = if (delta > 0) UsageActionType.STOCK_CORRECTED else UsageActionType.STOCK_CORRECTED,
                    amount = delta,
                    unit = item.unit,
                    at = LocalDateTime.now(),
                    notes = note
                )
            )
        }
    }

    /**
     * Log sửa thông tin thuốc (tên, hàm lượng, ghi chú...).
     * Không động vào tồn kho.
     */
    suspend fun logInfoEdited(
        medicineId: Long,
        note: String? = "Cập nhật thông tin thuốc"
    ) {
        usageLogDao.insert(
            UsageLogEntity(
                id = 0,
                medicineId = medicineId,
                memberId = null,
                actionType = UsageActionType.INFO_EDITED,
                amount = null,
                unit = null,
                at = LocalDateTime.now(),
                notes = note
            )
        )
    }
}
```

> Ghi chú: `STOCK_REMOVED` bạn có thể dùng riêng cho case “bỏ bớt nhưng không phải hết hạn”, nhưng để đơn giản mình gom vào `STOCK_CORRECTED`. Nếu bạn muốn phân biệt, ta có thể tách thêm một hàm `logStockRemoved()` tương tự `logExpiredDiscarded()`.

---

## 4. Gắn logger vào luồng app hiện có

### 4.1. AddMedicineFlow – gọi `logStockAdded`

Trong `AddMedicineViewModel.save()` (trước đó mình cho gọi `repository.logUsage(...)`), giờ sửa thành dùng `UsageLogger`:

```kotlin
@HiltViewModel
class AddMedicineViewModel @Inject constructor(
    private val repository: MedicineRepository,
    private val usageLogger: MedicineUsageLogger
) : ViewModel() {

    // ...

    suspend fun save(): Long {
        val s = _state.value
        val groupId = requireNotNull(s.selectedGroupId) { "Group not selected" }
        val cabinetId = requireNotNull(s.selectedCabinetId) { "Cabinet not selected" }

        // 1. Tạo Medicine
        val medicine = MedicineEntity(
            id = 0,
            name = s.name.ifBlank { "Thuốc mới" },
            brandName = s.brandName.ifBlank { null },
            form = s.form.ifBlank { "Không rõ dạng" },
            strength = s.strength.ifBlank { null },
            groupId = groupId,
            monographId = s.selectedMonographId,
            isPrescription = s.isPrescription,
            isForChildren = s.isForChildren,
            notes = null
        )
        val medicineId = repository.upsertMedicine(medicine)

        // 2. Tạo Inventory
        val qty = s.quantity.toFloatOrNull() ?: 0f
        val inventory = InventoryItemEntity(
            id = 0,
            medicineId = medicineId,
            cabinetId = cabinetId,
            ownerMemberId = s.selectedOwnerId,
            quantity = qty,
            unit = s.unit,
            expiryDate = s.expiryDate,
            locationNote = s.locationNote.ifBlank { null }
        )
        repository.upsertInventory(inventory)

        // 3. Log thêm tồn kho
        usageLogger.logStockAdded(
            medicineId = medicineId,
            memberId = s.selectedOwnerId,
            amount = qty,
            unit = s.unit,
            note = "Thêm mới vào tủ"
        )

        return medicineId
    }
}
```

---

### 4.2. Nút “Đã dùng / Đã uống” trong chi tiết thuốc

Ở `MedicineDetailScreen`, bạn thêm 1 nút:

```kotlin
@Composable
fun MedicineDetailScreen(
    medicineId: Long,
    inventoryId: Long?,      // optional: inventory cụ thể
    viewModel: MedicineDetailViewModel,
    onBackClick: () -> Unit
) {
    // ...
    Button(
        onClick = { viewModel.onTakeDoseClick() }
    ) {
        Text("Ghi nhận đã dùng")
    }
}
```

ViewModel:

```kotlin
@HiltViewModel
class MedicineDetailViewModel @Inject constructor(
    private val usageLogger: MedicineUsageLogger
) : ViewModel() {

    // state có: medicineId, selectedMemberId, selectedInventoryId, defaultAmount, defaultUnit...

    fun onTakeDoseConfirm(
        medicineId: Long,
        memberId: Long?,
        inventoryId: Long?,
        amount: Float?,
        unit: String?,
        note: String?
    ) {
        viewModelScope.launch {
            usageLogger.logDoseTaken(
                medicineId = medicineId,
                memberId = memberId,
                inventoryId = inventoryId,
                amount = amount,
                unit = unit,
                note = note
            )
        }
    }
}
```

UI có thể là 1 bottom sheet nhỏ:

* Thành viên (chip)
* Số lượng + đơn vị
* Ghi chú ngắn (tùy chọn)
* Nút “Lưu” ➜ gọi `onTakeDoseConfirm`

---

### 4.3. Action “Loại bỏ thuốc hết hạn”

Từ `UpcomingExpiriesCard`, bạn có thể thêm 1 icon “Đã bỏ”:

```kotlin
@Composable
private fun UpcomingExpiriesCard(
    list: List<UpcomingExpiry>,
    onDiscardClick: (inventoryId: Long) -> Unit
) {
    // ...
    list.forEach { item ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(/* ... */) {
                // tên thuốc + HSD + tủ…
            }
            IconButton(onClick = { onDiscardClick(item.inventoryId) }) {
                Icon(Icons.Rounded.Delete, contentDescription = "Đã bỏ thuốc hết hạn")
            }
        }
    }
}
```

ViewModel History (hoặc 1 ViewModel chung cho inventory):

```kotlin
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val usageLogger: MedicineUsageLogger
) : ViewModel() {

    // ...

    fun onDiscardExpired(inventoryId: Long) {
        viewModelScope.launch {
            usageLogger.logExpiredDiscarded(inventoryId)
        }
    }
}
```

---

### 4.4. Action “Chỉnh tồn kho”

Khi bạn có màn “Chỉnh số lượng” (input số mới), bạn tính delta:

```kotlin
fun onUpdateQuantity(inventoryId: Long, newQuantity: Float) {
    viewModelScope.launch {
        val current = inventoryDao.getById(inventoryId) ?: return@launch
        val delta = newQuantity - current.quantity
        usageLogger.logStockCorrected(
            inventoryId = inventoryId,
            delta = delta,
            note = "Điều chỉnh số lượng từ ${current.quantity} -> $newQuantity"
        )
    }
}
```

---

### 4.5. Action “Sửa thông tin thuốc”

Sau khi user sửa tên/hàm lượng/ghi chú và bạn `upsertMedicine`, log thêm:

```kotlin
fun onMedicineInfoSaved(medicine: MedicineEntity) {
    viewModelScope.launch {
        repository.upsertMedicine(medicine)
        usageLogger.logInfoEdited(
            medicineId = medicine.id,
            note = "Cập nhật thông tin thuốc"
        )
    }
}
```

---

## 5. Cập nhật format HistoryActivity cho enum mới

Trong `formatActivityTitle()` (HistoryScreen), thay switch-case:

```kotlin
private fun formatActivityTitle(act: HistoryActivity): String {
    val who = act.memberName ?: "Cả nhà"
    val med = act.medicineName ?: "một loại thuốc"

    return when (act.actionType) {
        UsageActionType.DOSE_TAKEN ->
            "$who đã dùng $med" + (act.amountDisplay?.let { " ($it)" } ?: "")

        UsageActionType.STOCK_ADDED ->
            "Thêm $med vào tủ" + (act.amountDisplay?.let { " (+$it)" } ?: "")

        UsageActionType.STOCK_REMOVED ->
            "Bớt bớt $med khỏi tủ" + (act.amountDisplay?.let { " (-$it)" } ?: "")

        UsageActionType.STOCK_CORRECTED ->
            "Điều chỉnh số lượng $med" + (act.amountDisplay?.let { " (Δ $it)" } ?: "")

        UsageActionType.EXPIRED_DISCARDED ->
            "Đã bỏ thuốc hết hạn: $med" + (act.amountDisplay?.let { " ($it)" } ?: "")

        UsageActionType.INFO_EDITED ->
            "Vừa cập nhật thông tin cho $med"
    }
}
```

---

### Tóm lại

* **Event set** rõ ràng ➜ History phân tích được hành vi thực: dùng thuốc, thêm/bớt, bỏ hết hạn, chỉnh info.
* **MedicineUsageLogger** = 1 chỗ duy nhất để log + chỉnh tồn kho, tránh rải `insert` lung tung.
* **History tab** bây giờ phản ánh đúng *“cuộc đời của tủ thuốc”* chứ không chỉ là số liệu khô khan.

Làm luôn cả hai, full set cho bạn nhé 😎
Mình sẽ làm:

1. **Bottom sheet “Ghi nhận đã dùng”** cho màn chi tiết thuốc
2. **Badge “dùng gần đây”** trên danh sách thuốc (GroupCabinet) – có thể reuse cho Home

Mình viết code theo đúng kiến trúc bạn đang dùng (Compose + ViewModel + logger mà mình đã thiết kế trước).

---

# 1. Bottom sheet “Ghi nhận đã dùng” (MedicineDetail)

## 1.1. UiState cho màn chi tiết + sheet

### `MedicineDetailUiState`

```kotlin
data class InventoryOptionUi(
    val id: Long,
    val label: String,        // "Nhà chính · 16 viên · HSD 10/2026"
    val unit: String,         // "viên"
    val defaultAmount: Float? // gợi ý: 1, 2...
)

data class LogDoseUiState(
    val isVisible: Boolean = false,
    val medicineName: String = "",
    val inventoryOptions: List<InventoryOptionUi> = emptyList(),
    val selectedInventoryId: Long? = null,
    val members: List<MemberEntity> = emptyList(),
    val selectedMemberId: Long? = null,
    val amount: String = "",
    val unit: String = "",
    val note: String = ""
)

data class MedicineDetailUiState(
    val medicineId: Long,
    val medicineName: String = "",
    val form: String = "",
    val strength: String? = null,
    val notes: String? = null,
    val inventories: List<InventoryOptionUi> = emptyList(),
    val defaultUnit: String = "viên",
    val logDose: LogDoseUiState = LogDoseUiState(),
    val isLoading: Boolean = true
)
```

---

## 1.2. ViewModel cho MedicineDetail

```kotlin
@HiltViewModel
class MedicineDetailViewModel @Inject constructor(
    private val medicineDao: MedicineDao,
    private val inventoryDao: InventoryDao,
    private val memberDao: MemberDao,
    private val usageLogger: MedicineUsageLogger,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val medicineId: Long = checkNotNull(savedStateHandle["medicineId"])

    private val _state = MutableStateFlow(
        MedicineDetailUiState(medicineId = medicineId)
    )
    val state: StateFlow<MedicineDetailUiState> = _state

    init {
        viewModelScope.launch {
            loadMedicine()
        }
    }

    private suspend fun loadMedicine() {
        _state.update { it.copy(isLoading = true) }

        // Tự lấy data từ dao – đây là skeleton, bạn chỉnh theo project thực tế
        val med = medicineDao.getById(medicineId)        // suspend
        val inventoryList = inventoryDao.getByMedicineId(medicineId) // suspend
        val members = memberDao.getAllOnce()

        val inventoryUi = inventoryList.map { inv ->
            InventoryOptionUi(
                id = inv.id,
                label = buildString {
                    append(inv.quantity.toInt())
                    append(" ${inv.unit} · ")
                    append("Tủ #${inv.cabinetId}")
                    inv.expiryDate?.let { d ->
                        append(" · HSD ")
                        append(d.toString())
                    }
                },
                unit = inv.unit,
                defaultAmount = 1f // bạn có thể tinh chỉnh theo form
            )
        }

        val defaultInventory = inventoryUi.firstOrNull()

        _state.update {
            it.copy(
                medicineName = med.name,
                form = med.form,
                strength = med.strength,
                notes = med.notes,
                inventories = inventoryUi,
                defaultUnit = defaultInventory?.unit ?: "viên",
                logDose = it.logDose.copy(
                    medicineName = med.name,
                    inventoryOptions = inventoryUi,
                    selectedInventoryId = defaultInventory?.id,
                    members = members,
                    selectedMemberId = members.firstOrNull()?.id,
                    amount = defaultInventory?.defaultAmount?.toString() ?: "1",
                    unit = defaultInventory?.unit ?: "viên"
                ),
                isLoading = false
            )
        }
    }

    // --- Điều khiển sheet ---

    fun showLogDoseSheet() {
        _state.update {
            it.copy(
                logDose = it.logDose.copy(isVisible = true)
            )
        }
    }

    fun hideLogDoseSheet() {
        _state.update {
            it.copy(
                logDose = it.logDose.copy(isVisible = false)
            )
        }
    }

    fun onLogDoseMemberSelected(memberId: Long?) {
        _state.update {
            it.copy(
                logDose = it.logDose.copy(selectedMemberId = memberId)
            )
        }
    }

    fun onLogDoseInventorySelected(inventoryId: Long) {
        val option = _state.value.logDose.inventoryOptions
            .firstOrNull { it.id == inventoryId }
        _state.update {
            it.copy(
                logDose = it.logDose.copy(
                    selectedInventoryId = inventoryId,
                    unit = option?.unit ?: it.logDose.unit
                )
            )
        }
    }

    fun onLogDoseAmountChange(amount: String) {
        _state.update {
            it.copy(
                logDose = it.logDose.copy(amount = amount)
            )
        }
    }

    fun onLogDoseUnitChange(unit: String) {
        _state.update {
            it.copy(
                logDose = it.logDose.copy(unit = unit)
            )
        }
    }

    fun onLogDoseNoteChange(note: String) {
        _state.update {
            it.copy(
                logDose = it.logDose.copy(note = note)
            )
        }
    }

    fun confirmLogDose() {
        val s = _state.value.logDose
        val amount = s.amount.toFloatOrNull()
        viewModelScope.launch {
            usageLogger.logDoseTaken(
                medicineId = _state.value.medicineId,
                memberId = s.selectedMemberId,
                inventoryId = s.selectedInventoryId,
                amount = amount,
                unit = s.unit.ifBlank { null },
                note = s.note.ifBlank { null }
            )
            hideLogDoseSheet()
        }
    }
}
```

> `medicineDao.getById`, `inventoryDao.getByMedicineId`, `memberDao.getAllOnce` bạn tự bổ sung DAO cho đúng project, mình chỉ phác skeleton.

---

## 1.3. MedicineDetailScreen + bottom sheet UI

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    viewModel: MedicineDetailViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val showSheet = state.logDose.isVisible

    // Container cho sheet
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideLogDoseSheet() },
            sheetState = sheetState
        ) {
            LogDoseBottomSheetContent(
                state = state.logDose,
                onMemberSelected = viewModel::onLogDoseMemberSelected,
                onInventorySelected = viewModel::onLogDoseInventorySelected,
                onAmountChange = viewModel::onLogDoseAmountChange,
                onUnitChange = viewModel::onLogDoseUnitChange,
                onNoteChange = viewModel::onLogDoseNoteChange,
                onCancel = viewModel::hideLogDoseSheet,
                onConfirm = viewModel::confirmLogDose
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.medicineName.ifBlank { "Chi tiết thuốc" }) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    // Nút "Đã dùng"
                    IconButton(onClick = { viewModel.showLogDoseSheet() }) {
                        Icon(Icons.Rounded.Check, contentDescription = "Ghi nhận đã dùng")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // Nội dung chi tiết thuốc (bạn có thể nối với UI hiện tại)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = state.medicineName,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = listOfNotNull(state.form, state.strength).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                state.notes?.takeIf { it.isNotBlank() }?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Ghi chú:", style = MaterialTheme.typography.titleSmall)
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Các vị trí trong tủ", style = MaterialTheme.typography.titleMedium)
                state.inventories.forEach {
                    Text("- ${it.label}", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.showLogDoseSheet() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ghi nhận đã dùng")
                }
            }
        }
    }
}
```

### Content của bottom sheet

```kotlin
@Composable
private fun LogDoseBottomSheetContent(
    state: LogDoseUiState,
    onMemberSelected: (Long?) -> Unit,
    onInventorySelected: (Long) -> Unit,
    onAmountChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Ghi nhận đã dùng",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = state.medicineName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Chọn thành viên
        Text("Ai dùng thuốc?", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.selectedMemberId == null,
                    onClick = { onMemberSelected(null) },
                    label = { Text("Cả nhà") }
                )
            }
            items(state.members) { mem ->
                FilterChip(
                    selected = mem.id == state.selectedMemberId,
                    onClick = { onMemberSelected(mem.id) },
                    label = { Text(mem.name) }
                )
            }
        }

        // Chọn lô / vị trí
        if (state.inventoryOptions.isNotEmpty()) {
            Text("Lấy từ vị trí nào?", style = MaterialTheme.typography.titleSmall)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.inventoryOptions.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onInventorySelected(opt.id) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = opt.id == state.selectedInventoryId,
                            onClick = { onInventorySelected(opt.id) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(opt.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // Số lượng + đơn vị
        Text("Liều đã dùng", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.amount,
                onValueChange = onAmountChange,
                label = { Text("Số lượng") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            var unitExpanded by remember { mutableStateOf(false) }
            val units = listOf("viên", "gói", "ml", "ống", "lọ")
            ExposedDropdownMenuBox(
                expanded = unitExpanded,
                onExpandedChange = { unitExpanded = !unitExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = state.unit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Đơn vị") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = unitExpanded,
                    onDismissRequest = { unitExpanded = false }
                ) {
                    units.forEach { u ->
                        DropdownMenuItem(
                            text = { Text(u) },
                            onClick = {
                                unitExpanded = false
                                onUnitChange(u)
                            }
                        )
                    }
                }
            }
        }

        // Ghi chú
        OutlinedTextField(
            value = state.note,
            onValueChange = onNoteChange,
            label = { Text("Ghi chú (tuỳ chọn)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Huỷ")
            }
            Button(
                onClick = onConfirm,
                modifier = Modifier.weight(1f)
            ) {
                Text("Lưu lại")
            }
        }
    }
}
```

Như vậy là:

* Màn chi tiết có nút “Ghi nhận đã dùng” ở AppBar + 1 button trong nội dung.
* Click → mở bottom sheet, chọn thành viên, vị trí, số lượng, ghi chú → `usageLogger.logDoseTaken`.

---

# 2. Badge “Dùng gần đây” trên danh sách thuốc (GroupCabinet)

Giờ làm phần **hiển thị “thuốc này đã dùng X ngày qua”** ở màn GroupCabinet.

## 2.1. DAO: Usage gần đây theo từng thuốc

Thêm vào `UsageLogDao`:

```kotlin
data class MedicineRecentUsageRow(
    val medicineId: Long,
    val lastUsedAt: String,
    val times: Int
)

@Query("""
    SELECT medicineId,
           MAX(at) AS lastUsedAt,
           COUNT(*) AS times
    FROM usage_logs
    WHERE actionType = 'DOSE_TAKEN'
      AND at >= :fromIso
    GROUP BY medicineId
""")
fun getMedicineRecentUsageSince(fromIso: String): Flow<List<MedicineRecentUsageRow>>
```

---

## 2.2. Model UI cho “recent usage”

```kotlin
data class MedicineRecentUsage(
    val medicineId: Long,
    val lastUsed: LocalDateTime,
    val timesInRange: Int
)
```

> Chúng ta dùng để tạo text như: “Dùng 3 lần · 2 ngày trước”.

---

## 2.3. GroupCabinetViewModel kết hợp inventory + usage

### Cập nhật `MedicineItemUi`

Thêm trường:

```kotlin
data class MedicineItemUi(
    val id: String,
    val name: String,
    val activeIngredient: String?,
    val expiryDisplay: String,
    val expiryStatus: ExpiryStatus,
    val quantityDisplay: String,
    val location: String,

    // NEW
    val recentlyUsed: Boolean,
    val recentUsageText: String?   // "Dùng 3 lần · Hôm qua" hoặc null nếu chưa dùng
)
```

### ViewModel

Giả sử ta có `GroupCabinetViewModel` như sau:

```kotlin
@HiltViewModel
class GroupCabinetViewModel @Inject constructor(
    private val medicineDao: MedicineDao,
    private val usageLogDao: UsageLogDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val groupId: String = checkNotNull(savedStateHandle["groupId"])

    private val _uiState = MutableStateFlow(GroupCabinetUiState())
    val uiState: StateFlow<GroupCabinetUiState> = _uiState

    init {
        observeData()
    }

    private fun observeData() {
        val rangeDays = 7L
        val fromIso = LocalDateTime.now().minusDays(rangeDays).toString()

        val inventoryFlow = medicineDao.getInventoryForGroup(groupId) // Flow<List<MedicineWithInventory>>
        val recentUsageFlow = usageLogDao.getMedicineRecentUsageSince(fromIso)

        viewModelScope.launch {
            combine(
                inventoryFlow,
                recentUsageFlow
            ) { inventoryList, recentUsageRows ->
                val usageMap = recentUsageRows.associateBy { it.medicineId }

                val itemsUi = inventoryList.map { mw ->
                    val usageRow = usageMap[mw.medicine.id]
                    val recentText = usageRow?.let { row ->
                        val last = LocalDateTime.parse(row.lastUsedAt)
                        buildRecentUsageText(last, row.times)
                    }

                    MedicineItemUi(
                        id = mw.medicine.id.toString(),
                        name = mw.medicine.name,
                        activeIngredient = mw.medicine.strength, // tuỳ bạn map lại
                        expiryDisplay = mw.expiryDate?.let { "HSD: $it" } ?: "Không rõ HSD",
                        expiryStatus = classifyExpiry(mw.expiryDate),
                        quantityDisplay = "${mw.quantity.toInt()} ${mw.unit}",
                        location = "Tủ #${mw.cabinetId}",
                        recentlyUsed = recentText != null,
                        recentUsageText = recentText
                    )
                }

                GroupCabinetUiState(
                    groupId = groupId,
                    items = itemsUi
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun classifyExpiry(date: LocalDate?): ExpiryStatus {
        if (date == null) return ExpiryStatus.OK
        val today = LocalDate.now()
        return when {
            date.isBefore(today) -> ExpiryStatus.EXPIRED
            date.isBefore(today.plusDays(30)) -> ExpiryStatus.SOON
            else -> ExpiryStatus.OK
        }
    }

    private fun buildRecentUsageText(
        lastUsed: LocalDateTime,
        times: Int
    ): String {
        val today = LocalDate.now()
        val lastDate = lastUsed.toLocalDate()
        val days = ChronoUnit.DAYS.between(lastDate, today)

        val dayText = when (days) {
            0L -> "Hôm nay"
            1L -> "Hôm qua"
            else -> "${days} ngày trước"
        }

        return "Dùng $times lần · $dayText"
    }
}

data class GroupCabinetUiState(
    val groupId: String = "",
    val items: List<MedicineItemUi> = emptyList()
)
```

> Ở đây mình dùng `HistoryRange = 7 ngày` cứng cho “dùng gần đây” (bạn có thể đưa vào setting nếu muốn).

---

## 2.4. Cập nhật UI `GroupCabinetScreen` để vẽ badge

Ở phiên bản trước, `GroupCabinetScreen` lấy `items` từ demo; giờ ta dùng từ `viewModel.uiState`.

```kotlin
@Composable
fun GroupCabinetScreen(
    groupId: String,
    onBackClick: () -> Unit,
    onMedicineClick: (String) -> Unit,
    viewModel: GroupCabinetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nhóm thuốc") }, // bạn có thể truyền label nếu cần
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "${uiState.items.size} thuốc trong nhóm này",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(12.dp)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.items) { med ->
                        MedicineRowCard(
                            item = med,
                            onClick = { onMedicineClick(med.id) }
                        )
                    }
                }
            }
        }
    }
}
```

### `MedicineRowCard` với badge “dùng gần đây”

```kotlin
@Composable
private fun MedicineRowCard(
    item: MedicineItemUi,
    onClick: () -> Unit
) {
    val extra = MaterialTheme.cabinetColors
    val statusColor = when (item.expiryStatus) {
        ExpiryStatus.OK -> extra.statusGood
        ExpiryStatus.SOON -> extra.statusWarning
        ExpiryStatus.EXPIRED -> extra.statusDanger
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Hàng trên: tên + HSD + số lượng
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    item.activeIngredient?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.expiryDisplay,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = item.quantityDisplay,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Hàng giữa: vị trí
            Text(
                text = item.location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Hàng dưới: badge "dùng gần đây" nếu có
            if (item.recentlyUsed && item.recentUsageText != null) {
                Spacer(modifier = Modifier.height(6.dp))
                AssistChip(
                    onClick = { /* không cần action, chỉ để hiển thị */ },
                    label = { Text(item.recentUsageText) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        labelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}
```

---

## 2.5. Gợi ý reuse badge cho Home

* Ở Home, mỗi `MedicineGroupUi` có thể thêm:

```kotlin
val recentlyUsedCount: Int // số thuốc trong nhóm có recentlyUsed = true
```

* Khi build `groups` từ DB, bạn hoàn toàn có thể:

  * Lấy danh sách `medicineId` trong group
  * Nhìn vào `usageMap` từ `getMedicineRecentUsageSince`
  * Đếm bao nhiêu medicine thuộc group này có log trong 7 ngày qua → gán `recentlyUsedCount`.

* Trong `GroupCard` (Home), thêm 1 dòng nhỏ:

```kotlin
if (group.recentlyUsedCount > 0) {
    Text(
        text = "${group.recentlyUsedCount} thuốc đã được dùng trong 7 ngày qua",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary
    )
}
```

Như vậy:

* Ở **Home**: user thấy nhóm nào đang được gia đình dùng nhiều gần đây.
* Ở **GroupCabinet**: mỗi thuốc có badge “Dùng 3 lần · 2 ngày trước”.
* Ở **History tab**: vẫn có thống kê tổng, top thuốc, top người, chart theo ngày.

---

Ok, giờ mình gom lại “vũ trụ Tủ Thuốc” cho gọn và thông minh nha 😌

Mình chia làm 2 phần đúng yêu cầu:

1. **Sơ đồ luồng event** (add thuốc → log → history → badge)
2. **Review kiến trúc tổng thể Tủ Thuốc** + gợi ý dọn lại cho gọn, dễ maintain

---

## 1. Sơ đồ luồng event – từ hành động → log → history → badge

### 1.1. Bức tranh tổng thể (big picture)

```text
UI (Screens + BottomSheet)
        │
        ▼
ViewModel (AddMedicineVM, MedicineDetailVM, GroupCabinetVM, HistoryVM)
        │
        ▼
Domain services
    - MedicineRepository
    - HistoryRepository
    - MedicineUsageLogger   ← CHỖ DUY NHẤT ghi UsageLog + chỉnh inventory
        │
        ▼
Data layer (Room)
    - DAOs: MedicineDao, InventoryDao, UsageLogDao, MemberDao...
        │
        ▼
Flows từ DB
    - InventoryDao.getInventoryForGroup(...)
    - UsageLogDao.getDailyUsageSince(...)
    - UsageLogDao.getMedicineRecentUsageSince(...)
        │
        ▼
ViewModel (GroupCabinetVM, HistoryVM, HomeVM)
        │
        ▼
UI:
    - HistoryScreen (chart, top thuốc, top member, expiry...)
    - GroupCabinetScreen (badge "dùng gần đây")
    - HomeScreen (nhóm nào dùng nhiều gần đây)
```

---

### 1.2. Flow 1 – Thêm thuốc mới (AddMedicine)

**Event:** user thêm thuốc vào tủ.

```text
AddMedicineScreen
    └─(bấm "Lưu vào tủ")→ AddMedicineViewModel.save()
        1. Tạo MedicineEntity → MedicineRepository.upsertMedicine()
        2. Tạo InventoryItemEntity → MedicineRepository.upsertInventory()
        3. Gọi MedicineUsageLogger.logStockAdded(...)
                └→ UsageLogDao.insert(UsageActionType.STOCK_ADDED)

DB được cập nhật:
    - medicines
    - inventory_items
    - usage_logs

Các màn hình hưởng lợi:
    - GroupCabinetViewModel:
        * đọc InventoryDao.getInventoryForGroup(groupId)
        * list thuốc mới xuất hiện ngay
    - HistoryViewModel:
        * HistoryRepository.getOverview() → tổng số event tăng
        * RecentActivitiesCard thêm dòng "Thêm X vào tủ (+16 viên)"
        * nếu có logic riêng cho STOCK_ADDED thì top chart / timeline cũng phản ánh
```

---

### 1.3. Flow 2 – Ghi nhận “ĐÃ DÙNG” (Dose taken) từ bottom sheet

**Event:** trong `MedicineDetailScreen` bấm “Ghi nhận đã dùng”.

```text
MedicineDetailScreen
    └─(bấm "Ghi nhận đã dùng")→ show bottom sheet
        └─(bấm "Lưu lại")→ MedicineDetailViewModel.confirmLogDose()
             └→ MedicineUsageLogger.logDoseTaken(
                     medicineId,
                     memberId,
                     inventoryId,
                     amount,
                     unit,
                     note
                 )
                 1. Nếu có inventoryId & amount:
                      - InventoryDao.getById()
                      - update quantity = quantity - amount
                 2. UsageLogDao.insert(UsageActionType.DOSE_TAKEN, ...)

DB cập nhật:
    - inventory_items: số lượng giảm
    - usage_logs: thêm 1 dòng DOSE_TAKEN

Phản ánh ra UI:

1) GroupCabinetViewModel
   - InventoryDao.getInventoryForGroup() → số lượng hiển thị giảm
   - UsageLogDao.getMedicineRecentUsageSince(7 ngày)
        → buildRecentUsageText(...) → "Dùng 3 lần · Hôm qua"
   - MedicineItemUi.recentlyUsed = true + recentUsageText ≠ null
   => Card thuốc có badge AssistChip: "Dùng 3 lần · Hôm qua"

2) HistoryViewModel
   - HistoryRepository.getOverview(): 
       totalDoses++, activeDays cập nhật nếu là ngày mới
   - getTopMedicines(): thuốc này nhảy lên top
   - getTopMembers(): thành viên đó nhảy lên top
   - getDailyUsage(): chart bar của ngày hôm đó tăng thêm 1
   - getRecentActivities(): thêm dòng "Bé Na đã dùng Paracetamol 500mg (2 viên)"
```

---

### 1.4. Flow 3 – Bỏ thuốc hết hạn (Expired discarded)

**Event:** trong History / danh sách “Thuốc sắp hết hạn”, user bấm icon “Đã bỏ”.

```text
UpcomingExpiriesCard
   └─(bấm icon delete)→ HistoryViewModel.onDiscardExpired(inventoryId)
        └→ MedicineUsageLogger.logExpiredDiscarded(inventoryId)
            1. InventoryDao.getById(inventoryId)
            2. update quantity = 0
            3. UsageLogDao.insert(UsageActionType.EXPIRED_DISCARDED, amount = quantity cũ)

DB:
    - inventory_items: thuốc đó còn 0 trong tủ
    - usage_logs: thêm event EXPIRED_DISCARDED

UI:

- GroupCabinetViewModel:
    * InventoryDao.getInventoryForGroup() → nếu quantity=0 bạn có thể:
        - ẩn thuốc (nếu chọn ẩn khi hết hàng)
        - hoặc hiển thị "0 viên"
- HistoryViewModel:
    * getUpcomingExpiries(): item biến mất khỏi danh sách “sắp hết hạn”
    * getRecentActivities(): thêm dòng "Đã bỏ thuốc hết hạn: Paracetamol 500mg (16 viên)"
```

---

### 1.5. Flow 4 – Chỉnh tồn kho thủ công (Stock corrected)

**Event:** user chỉnh số lượng trong màn chi tiết / màn tồn kho.

```text
UI chỉnh số lượng
    └→ ViewModel.onUpdateQuantity(inventoryId, newQuantity)
        1. InventoryDao.getById(inventoryId)
        2. tính delta = newQuantity - current.quantity
        3. MedicineUsageLogger.logStockCorrected(inventoryId, delta, note)

Logger:
    - update quantity = newQuantity
    - insert UsageLogEntity(UsageActionType.STOCK_CORRECTED, amount=delta)

History:
   - RecentActivitiesCard: "Điều chỉnh số lượng Paracetamol (Δ -4 viên)"
   - Overview: tuỳ bạn có tính STOCK_CORRECTED vào tổng quan không (thường là không, chỉ DOSE_TAKEN)
```

---

### 1.6. Flow 5 – Sửa thông tin thuốc (Info edited)

**Event:** user sửa tên/hàm lượng/ghi chú ở `MedicineDetailScreen`.

```text
UI form "Sửa thông tin thuốc"
   └→ ViewModel.onMedicineInfoSaved(medicine)
        1. MedicineRepository.upsertMedicine(medicine)
        2. MedicineUsageLogger.logInfoEdited(medicine.id, "Cập nhật thông tin thuốc")

History:
   - RecentActivitiesCard: "Vừa cập nhật thông tin cho Paracetamol 500mg"
   - Các nơi khác (GroupCabinet, History list, Dược thư) đã luôn hiển thị tên mới.
```

---

## 2. Review kiến trúc tổng thể Tủ Thuốc & đề xuất “dọn cho gọn”

Mình tổng kết kiến trúc hiện tại (theo những gì mình với bạn đã xây) + đề xuất chỉnh lại nhẹ cho **rõ lớp, ít trùng lặp, dễ mở rộng**.

### 2.1. Layering: đang đi đúng hướng ✅

Bạn đang có 3 lớp rất rõ:

1. **Data layer (Room)**

   * `AppDatabase`, `Converters`
   * Entities: `CabinetEntity`, `MemberEntity`, `MedicineGroupEntity`,
     `DrugMonographEntity`, `MedicineEntity`, `InventoryItemEntity`, `UsageLogEntity`
   * DAOs: `MedicineDao`, `InventoryDao`, `UsageLogDao`, `MemberDao`, `CabinetDao`, `MedicineGroupDao`, `DrugMonographDao`

2. **Domain / Repository layer**

   * `MedicineRepository` (quản lý thuốc + tồn kho cơ bản)
   * `HistoryRepository` (tổng hợp thống kê, daily usage, top thuốc, top member…)
   * `MedicineUsageLogger` (service domain cho logging + điều chỉnh tồn kho)

3. **UI layer (Compose + ViewModel)**

   * Home: `HomeScreen` + `HomeViewModel`
   * Group: `GroupCabinetScreen` + `GroupCabinetViewModel`
   * Detail: `MedicineDetailScreen` + `MedicineDetailViewModel`
   * Add flow: `AddMedicineScreen` + `AddMedicineViewModel`
   * Dược thư: `DrugReferenceScreen`, `DrugMonographDetailScreen`
   * History: `HistoryScreen` + `HistoryViewModel`

→ Về **hướng kiến trúc**, bạn đang rất ổn: MVVM + Repository + Room, domain service riêng cho logger.
Mình chỉ đề xuất **dọn & chuẩn hoá** vài điểm sau để sau này team/AI đỡ rối.

---

### 2.2. Đề xuất 1 – Chỉ cho ViewModel nói chuyện với *Repository / Domain service*, không nói chuyện trực tiếp với DAO

Hiện trong skeleton:

* `HistoryViewModel` dùng `HistoryRepository` ✅
* Một số ViewModel khác (ví dụ `MedicineDetailViewModel`) mình có dùng trực tiếp `medicineDao`, `inventoryDao`, `memberDao` (cho nhanh).

👉 Gợi ý **“clean” hơn**:

* Tạo thêm repositories nhỏ:

  * `CabinetRepository`
  * `MemberRepository`
  * (hoặc `HouseholdRepository` chứa Cabinet + Member luôn)
* Cho tất cả ViewModel chỉ inject:

  * `MedicineRepository`
  * `HistoryRepository`
  * `HouseholdRepository` (Cabinet + Member)
  * `MedicineUsageLogger`

Trong `MedicineDetailViewModel.loadMedicine()`:

* Thay vì gọi thẳng DAO:

  * gọi `medicineRepository.getMedicineWithInventory(medicineId)` (suspend hoặc Flow)
  * gọi `householdRepository.getMembers()`

=> Ưu điểm:

* Dễ thay đổi logic truy vấn mà không chạm ViewModel
* Bạn muốn thêm cache, thêm xử lý fallback cũng ở repository.

---

### 2.3. Đề xuất 2 – Dùng “mapper” rõ ràng giữa DAO Row ↔ UI model

Hiện có nhiều model “Row” / “Ui”:

* `MedicineWithInventory` (projection từ SQL)
* `MedicineItemUi` (cho GroupCabinet)
* `InventoryOptionUi` (cho bottom sheet “Đã dùng”)
* `UpcomingExpiry`, `HistoryActivity`, `TopMedicineUsage`…

👉 Để đỡ **copy-paste code mapping** lung tung trong ViewModel, bạn có thể:

* Tạo gói `mapper/` hoặc file extension:

```kotlin
fun MedicineWithInventory.toGroupItem(
    recentUsage: MedicineRecentUsage?
): MedicineItemUi { ... }

fun ExpiringItemRow.toUpcomingExpiry(): UpcomingExpiry { ... }

fun DailyUsageRow.toUsagePerDay(): UsagePerDay { ... }
```

* Tất cả mapping này để ở **data layer/domain layer**, không để ở UI.
* ViewModel chỉ cần gọi mấy hàm map này, không tự xử lý `ChronoUnit`, `format...`, `coerceAtLeast` tùm lum.

---

### 2.4. Đề xuất 3 – `MedicineUsageLogger` là “domain service” chính thức

Hiện nó đã:

* Trừ tồn kho
* Ghi usage log
* Bọc trong `db.withTransaction { ... }`

Mình recommend:

* Cho **mọi logic thay đổi tồn kho + usage log** đều đi qua đây:

  * AddMedicineFlow: đã dùng `logStockAdded` ✅
  * Ghi nhận đã dùng: `logDoseTaken` ✅
  * Bỏ thuốc hết hạn: `logExpiredDiscarded` ✅
  * Chỉnh tồn kho: `logStockCorrected` ✅
  * Sửa info thuốc: `logInfoEdited` ✅

Không cho bất kì ViewModel nào:

* tự gọi `inventoryDao.update()` + `usageLogDao.insert()` song song.
  → Tránh vụ lệch data (quên log, hoặc log nhưng quên update tồn kho).

Bạn đang làm đúng hướng; chỉ cần **kỷ luật**:

> “mutation” nào đụng tới inventory + usage → bắt buộc đi qua `MedicineUsageLogger`.

---

### 2.5. Đề xuất 4 – Chuẩn hoá Date/Time

Hiện trạng:

* DB dùng `String` + `TypeConverter` ↔ `LocalDate` / `LocalDateTime`.
* Một số chỗ để `at: String` trong Row, rồi `LocalDateTime.parse`.
* Format hiển thị dùng nhiều `DateTimeFormatter` khác nhau.

Gợi ý:

1. **Trong Entity:**

   * `expiryDate: LocalDate?` ✅
   * `at: LocalDateTime` ✅ (UsageLogEntity)

2. **Trong Row (DAO projections):**

   * Để dạng `String` là ok (SQL `DATE(at)`…), chuyển tại Repository/Mapper.

3. **Chuẩn hóa Formatter:**

   * Tạo file `DateFormats.kt`:

     ```kotlin
     object DateFormats {
         val dayMonth = DateTimeFormatter.ofPattern("dd/MM")
         val dateTimeShort = DateTimeFormatter.ofPattern("HH:mm dd/MM")
         val isoDate: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
         val isoDateTime: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
     }
     ```

   * Tất cả `format()`/`parse()` dùng chung từ đây.

   * Nếu sau này muốn đổi format theo locale (VN/EN), chỉ cần sửa 1 chỗ.

---

### 2.6. Đề xuất 5 – Package structure rõ theo “feature”

Thay vì chia theo “layer” hoàn toàn (ui/, data/, domain/), bạn có thể áp dụng kiểu **Hybrid**:

```text
com.tuthuoc.app
 ├─ data
 │   ├─ local
 │   │   ├─ AppDatabase.kt
 │   │   ├─ entity/
 │   │   └─ dao/
 │   └─ repository/
 ├─ domain
 │   ├─ model/      (HistoryOverview, UpcomingExpiry,... nếu muốn tách khỏi data)
 │   └─ service/
 │       └─ MedicineUsageLogger.kt
 └─ feature
     ├─ home/
     │   ├─ HomeScreen.kt
     │   ├─ HomeViewModel.kt
     │   └─ HomeModels.kt
     ├─ group/
     │   ├─ GroupCabinetScreen.kt
     │   ├─ GroupCabinetViewModel.kt
     │   └─ GroupModels.kt
     ├─ medicine_detail/
     ├─ add_medicine/
     ├─ drug_reference/
     └─ history/
         ├─ HistoryScreen.kt
         ├─ HistoryViewModel.kt
         └─ HistoryModels.kt
```

Ưu điểm:

* Mỗi feature (history, group, detail) tự “gói” UI + ViewModel + model UI của nó.
* Data/domain vẫn là “core” dùng chung ở trên.

---

### 2.7. Đề xuất 6 – Index & performance

Vì bạn có thể có khá nhiều log / thuốc:

* Với `usage_logs`, nên chắc chắn có index:

```kotlin
@Entity(
    tableName = "usage_logs",
    indices = [
        Index("medicineId"),
        Index("memberId"),
        Index("at"),
        Index("actionType")
    ]
)
data class UsageLogEntity( ... )
```

* Với `inventory_items`, index `medicineId`, `cabinetId`, `expiryDate` như đã có là hợp lý.

→ Đảm bảo query History & “Thuốc sắp hết hạn” nhanh, không lag UI.

---

### 2.8. Đề xuất 7 – Một chút về UX copywriting

Bạn đang đi đúng vibe:

* History = “Nhật ký tủ thuốc” (rất nice)
* Các đoạn:

  * “Mỗi lần ghi nhận giúp bạn nhớ lại hành trình chăm sóc sức khoẻ của cả nhà.”
  * “Thuốc được dùng nhiều nhất”, “Ai dùng thuốc nhiều nhất”, “Thuốc sắp hết hạn”…

Khi lên production, có thể thêm **1–2 câu nhắc nhẹ** để user hiểu:

* “Ứng dụng không thay thế tư vấn y khoa. Luôn hỏi ý kiến bác sĩ khi cần.”
* “Thông tin về liều dùng, an toàn chỉ mang tính tham khảo.”

Chỉ cần 1 đoạn nhỏ ở màn Dược thư + History là đủ.

---

Ok, mình build luôn **HomeScreen hoàn chỉnh** cho app Tủ Thuốc theo kiểu tủ kính, có badge “X thuốc đã dùng 7 ngày qua” + bottom bar nhé 😎
Mình chia thành 3 phần:

1. Model + DAO + Repository cho Home
2. `HomeViewModel`
3. `HomeScreen` (UI tủ kính + bottom bar + FAB)

Bạn có thể copy từng khối vào project.

---

## 1. Model + DAO + Repository cho Home

### 1.1. UI model cho Home

**File gợi ý:** `feature/home/HomeModels.kt`

```kotlin
data class GroupSummaryUi(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorKey: String,
    val medicineCount: Int,
    val expiringSoonCount: Int,
    val recentlyUsedCount: Int
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val groups: List<GroupSummaryUi> = emptyList()
)
```

---

### 1.2. DAO – các query tổng hợp theo nhóm

#### 1) `MedicineGroupDao` – lấy danh sách nhóm

```kotlin
@Dao
interface MedicineGroupDao {

    @Query("SELECT * FROM medicine_groups ORDER BY label")
    fun getAllGroupsFlow(): Flow<List<MedicineGroupEntity>>
}
```

*(Giả sử entity `medicine_groups` bạn đã có: `id`, `label`, `iconKey`, `colorKey`…)*

---

#### 2) `MedicineDao` – số thuốc trong mỗi nhóm

```kotlin
data class GroupMedicineCountRow(
    val groupId: String,
    val count: Int
)

@Dao
interface MedicineDao {

    // ... các hàm khác

    @Query("""
        SELECT groupId AS groupId,
               COUNT(DISTINCT id) AS count
        FROM medicines
        GROUP BY groupId
    """)
    fun getMedicineCountsByGroup(): Flow<List<GroupMedicineCountRow>>
}
```

---

#### 3) `InventoryDao` – số thuốc sắp hết hạn trong từng nhóm

```kotlin
data class GroupExpiringCountRow(
    val groupId: String,
    val count: Int
)

@Dao
interface InventoryDao {

    // ... getExpiringSoon, getById, update đã có

    @Query("""
        SELECT m.groupId AS groupId,
               COUNT(DISTINCT m.id) AS count
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        WHERE i.expiryDate IS NOT NULL
          AND i.expiryDate <= :toDate
        GROUP BY m.groupId
    """)
    fun getExpiringCountsByGroup(
        toDate: String // "YYYY-MM-DD"
    ): Flow<List<GroupExpiringCountRow>>
}
```

---

#### 4) `UsageLogDao` – số thuốc đã được dùng (ít nhất 1 lần) trong 7 ngày qua theo nhóm

```kotlin
data class GroupRecentUsageCountRow(
    val groupId: String,
    val medicineCount: Int
)

@Dao
interface UsageLogDao {

    // ... các query history khác

    @Query("""
        SELECT m.groupId AS groupId,
               COUNT(DISTINCT u.medicineId) AS medicineCount
        FROM usage_logs u
        JOIN medicines m ON m.id = u.medicineId
        WHERE u.actionType = 'DOSE_TAKEN'
          AND u.at >= :fromIso
        GROUP BY m.groupId
    """)
    fun getGroupRecentUsageCountsSince(
        fromIso: String // LocalDateTime.toString()
    ): Flow<List<GroupRecentUsageCountRow>>
}
```

---

### 1.3. HomeRepository – gom data cho HomeScreen

**File:** `feature/home/HomeRepository.kt`

```kotlin
interface HomeRepository {
    fun observeGroupSummaries(): Flow<List<GroupSummaryUi>>
}
```

**Impl:** `feature/home/HomeRepositoryImpl.kt`

```kotlin
class HomeRepositoryImpl @Inject constructor(
    private val medicineGroupDao: MedicineGroupDao,
    private val medicineDao: MedicineDao,
    private val inventoryDao: InventoryDao,
    private val usageLogDao: UsageLogDao
) : HomeRepository {

    override fun observeGroupSummaries(): Flow<List<GroupSummaryUi>> {
        val groupsFlow = medicineGroupDao.getAllGroupsFlow()

        val medCountsFlow = medicineDao.getMedicineCountsByGroup()

        val toDate = LocalDate.now().plusDays(30).toString()
        val expiringFlow = inventoryDao.getExpiringCountsByGroup(toDate)

        val fromIso = LocalDateTime.now().minusDays(7).toString()
        val recentUsageFlow = usageLogDao.getGroupRecentUsageCountsSince(fromIso)

        return combine(
            groupsFlow,
            medCountsFlow,
            expiringFlow,
            recentUsageFlow
        ) { groups, medCounts, expCounts, recentCounts ->
            val medMap = medCounts.associateBy { it.groupId }
            val expMap = expCounts.associateBy { it.groupId }
            val recentMap = recentCounts.associateBy { it.groupId }

            groups.map { g ->
                val medCount = medMap[g.id]?.count ?: 0
                val expCount = expMap[g.id]?.count ?: 0
                val recent = recentMap[g.id]?.medicineCount ?: 0

                GroupSummaryUi(
                    id = g.id,
                    label = g.label,
                    iconKey = g.iconKey,
                    colorKey = g.colorKey,
                    medicineCount = medCount,
                    expiringSoonCount = expCount,
                    recentlyUsedCount = recent
                )
            }
        }
    }
}
```

> Ở đây mình cố tình để logic “thông minh” ở Repository, ViewModel chỉ đọc `Flow<List<GroupSummaryUi>>`.

---

## 2. HomeViewModel

**File:** `feature/home/HomeViewModel.kt`

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        viewModelScope.launch {
            homeRepository.observeGroupSummaries()
                .onStart { _uiState.update { it.copy(isLoading = true) } }
                .collect { groups ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        groups = groups
                    )
                }
        }
    }
}
```

---

## 3. HomeScreen – Tủ kính + bottom bar + FAB

Giờ là phần “mặt tiền” đẹp 😌

* Tủ kính = 1 **Box/Card lớn** với nền glassy + `LazyVerticalGrid` 2 cột cho các group.
* Mỗi group = “ngăn tủ” (`GroupCabinetTile`).
* Dưới cùng = **floating bottom bar** (Home / Lịch sử / Cài đặt).
* FAB `+` để thêm thuốc.

### 3.1. Enum bottom nav

**File:** `feature/home/HomeNav.kt`

```kotlin
enum class HomeDestination {
    HOME,
    HISTORY,
    SETTINGS
}
```

---

### 3.2. HomeScreen tổng

**File:** `feature/home/HomeScreen.kt`

```kotlin
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    currentDestination: HomeDestination = HomeDestination.HOME,
    onGroupClick: (String) -> Unit,
    onAddMedicineClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tủ thuốc gia đình") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMedicineClick
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Thêm thuốc")
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            FloatingBottomBar(
                current = currentDestination,
                onHomeClick = { /* đang ở home, có thể scroll top */ },
                onHistoryClick = onHistoryClick,
                onSettingsClick = onSettingsClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                if (state.groups.isEmpty()) {
                    EmptyHomeHint()
                } else {
                    HomeCabinet(
                        groups = state.groups,
                        onGroupClick = onGroupClick
                    )
                }
            }
        }
    }
}
```

---

### 3.3. Tủ kính – `HomeCabinet`

```kotlin
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeCabinet(
    groups: List<GroupSummaryUi>,
    onGroupClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Chạm vào từng ngăn tủ để xem các thuốc bên trong.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(12.dp)
        ) {
            // tủ kính: grid 2 cột các ngăn
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(groups, key = { it.id }) { group ->
                    GroupCabinetTile(
                        group = group,
                        onClick = { onGroupClick(group.id) }
                    )
                }
            }
        }
    }
}
```

---

### 3.4. Card group – “ngăn tủ kính”

```kotlin
@Composable
private fun GroupCabinetTile(
    group: GroupSummaryUi,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    val hasRecent = group.recentlyUsedCount > 0
    val borderColor = if (hasRecent) {
        primary.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Tiêu đề ngăn tủ
            Text(
                text = group.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Dòng stats
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${group.medicineCount} thuốc",
                    style = MaterialTheme.typography.bodySmall
                )

                if (group.expiringSoonCount > 0) {
                    Text(
                        text = "${group.expiringSoonCount} thuốc sắp hết hạn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (group.recentlyUsedCount > 0) {
                    Text(
                        text = "${group.recentlyUsedCount} thuốc đã được dùng trong 7 ngày qua",
                        style = MaterialTheme.typography.bodySmall,
                        color = primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Thanh “kính” gợi cảm giác ngăn tủ
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f)
                            )
                        )
                    )
            )
        }
    }
}
```

*(Nếu bạn có system `iconKey` → biểu tượng riêng cho nhóm, có thể thêm 1 `Icon` nhỏ ở góc trên phải.)*

---

### 3.5. Home rỗng – gợi user thêm thuốc

```kotlin
@Composable
private fun EmptyHomeHint() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MedicalServices,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Tủ thuốc của bạn đang trống.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Hãy nhấn nút “+” để thêm những thuốc đầu tiên vào tủ.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
```

---

### 3.6. Floating bottom bar

```kotlin
@Composable
private fun FloatingBottomBar(
    current: HomeDestination,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(999.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ),
            modifier = Modifier
                .wrapContentWidth()
                .height(56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                BottomBarItem(
                    icon = Icons.Rounded.Home,
                    label = "Tủ thuốc",
                    selected = current == HomeDestination.HOME,
                    onClick = onHomeClick
                )
                BottomBarItem(
                    icon = Icons.Rounded.History,
                    label = "Nhật ký",
                    selected = current == HomeDestination.HISTORY,
                    onClick = onHistoryClick
                )
                BottomBarItem(
                    icon = Icons.Rounded.Settings,
                    label = "Cài đặt",
                    selected = current == HomeDestination.SETTINGS,
                    onClick = onSettingsClick
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
```

---

### 3.7. Hook vào NavHost (gợi ý nhanh)

Trong `NavHost` chính của app, bạn có thể:

```kotlin
composable("home") {
    HomeScreen(
        currentDestination = HomeDestination.HOME,
        onGroupClick = { groupId -> navController.navigate("group/$groupId") },
        onAddMedicineClick = { navController.navigate("add_medicine") },
        onHistoryClick = { navController.navigate("history") },
        onSettingsClick = { navController.navigate("settings") }
    )
}
```

---

Như vậy:

* **HomeScreen** = tủ kính nhiều ngăn, mỗi ngăn là 1 nhóm thuốc có:

  * Tổng số thuốc
  * Số thuốc sắp hết hạn (≤ 30 ngày)
  * Số thuốc đã được dùng ít nhất 1 lần trong 7 ngày qua
* **History tab** + **badge “dùng gần đây”** ở GroupCabinet + **bottom bar** đều đã khớp logic event/log mà mình với bạn xây từ trước.

Nếu bạn muốn bước tiếp, mình có thể:

* Viết luôn `SettingsScreen` skeleton (các toggle kiểu: ẩn thuốc hết hàng, cảnh báo HSD, đơn vị mặc định, language vv.),
* Hoặc gộp toàn bộ spec/kiến trúc Tủ Thuốc thành 1 file Markdown “Tủ Thuốc v1 – Product & Tech Spec” để bạn dùng như tài liệu chính thức của app.
 dự án.

Rồi, chơi bản **Tủ Thuốc Pro – v2+ / vision “endgame”** luôn, không rón rén nữa 😎
Mọi thứ dưới đây đều bám vào 3 nguyên tắc:

* Không thay thế bác sĩ.
* Không dùng backend/ API trả phí.
* Vẫn logic, làm được (dù có cái để cho “tương lai gần”).

---

# 10. Tủ Thuốc v2+ – “Smart Medicine Cabinet”

## 10.1. Triết lý v2

* v1: **“Bản đồ & nhật ký tủ thuốc”** – biết nhà có gì, ở đâu, đã dùng như thế nào.
* v2+: nâng lên thành **“Smart Cabinet”**:

  * Thông minh về tồn kho, hạn dùng.
  * Hiểu cơ bản về thành phần thuốc.
  * Biết bối cảnh gia đình (ai dị ứng gì, đang uống gì).
  * Hỗ trợ chuẩn bị câu hỏi & thông tin khi đi khám bác sĩ.

> Vẫn không chẩn đoán bệnh, không kê đơn – chỉ giúp **quản lý thuốc & thông tin tốt hơn**.

---

## 10.2. Các trụ cột v2

### A. Smart Inventory & Multi-tủ

1. **Multi-household / multi-cabinet**

   * Không chỉ “Tủ thuốc gia đình” mà có:

     * Tủ nhà chính.
     * Tủ ở nhà bố mẹ.
     * Tủ ở phòng khám riêng / công ty.
   * Thêm entity:

     * `HouseholdEntity(id, name, address?, notes?)`
   * Mỗi `Cabinet` thuộc 1 `Household`.
   * UI:

     * Trên Home có dropdown “Nhà hiện tại”: `Nhà mình`, `Nhà bố mẹ`, `Công ty`.
     * Mỗi nhà có tủ kính riêng.

2. **Batch operations (tác vụ hàng loạt)**

   * Dọn tủ 1 lần có thể:

     * Tick nhiều thuốc → “Đánh dấu đã bỏ hết hạn”.
     * Tick nhiều thuốc → “Gộp thành 1 dòng” (2 hộp cùng loại).
   * UI:

     * Long-press vào thuốc → vào chế độ chọn nhiều → bottom bar:

       * “Bỏ hết hạn”.
       * “Gộp tồn kho” (nếu cùng hoạt chất/schema).

3. **Scan nhanh khi thêm thuốc**

   * v2 offline / free-tier:

     * Cho phép chụp ảnh vỏ hộp:

       * Lưu ảnh kèm medicine (để sau này nhìn lại).
       * OCR offline (on-device ML Kit / Tesseract) để đọc sơ `Paracetamol 500mg` → gợi sẵn tên & hàm lượng (optional).
   * Nếu sau này có backend:

     * Dùng barcode/QR để lookup mã thuốc từ nguồn chuẩn (VN/WHO) – nhưng trong spec vẫn để “tương lai”.

---

### B. Deep Drug Reference & Knowledge (Dược thư nâng cao)

1. **Dược thư chi tiết (DrugMonograph v2)**
   Mở rộng `DrugMonographEntity`:

   ```text
   - activeIngredient
   - brandExamples        (các tên thương mại phổ biến)
   - indicationsSummary   (chỉ định)
   - contraindications    (chống chỉ định chính)
   - pregnancyLactation   (mang thai/cho con bú – chỉ ở mức cảnh báo chung)
   - pediatricNotes       (ghi chú cho trẻ em – KHÔNG tự tính liều)
   - elderlyNotes         (người cao tuổi)
   - doseNotes            (nguyên tắc liều – mức tổng quát: “tuân theo chỉ định bác sĩ…” + dạng câu chung)
   - interactionTags      (nhóm tương tác cơ bản, ví dụ: “NSAID”, “Anticoagulant”)
   - storageNotes         (bảo quản)
   - warningLevel         (LOW/MEDIUM/HIGH – dựa trên độ “nhạy cảm” của thuốc: kháng sinh, corticoid,…)
   ```

   > Nội dung lấy từ nguồn uy tín, gói vào app hoặc tải 1 lần về (JSON), **không tự bịa**.

2. **Viewer dược thư pro**

   * Tab riêng “Dược thư”:

     * Tìm theo hoạt chất, tên thương mại, nhóm tác dụng.
   * Màn chi tiết:

     * Khu vực **“Ngôn ngữ chuyên môn”** (text chuẩn dược thư).
     * Khu vực **“Giải thích dễ hiểu”** (AI layer v2 – xem bên dưới).

3. **“Chuẩn bị cho lần đi khám” (Visit Prep)**

   * Tính năng: user chọn thuốc đang dùng → app tạo **bản tóm tắt**:

     * Danh sách thuốc (tên, hàm lượng, liều hiện user ĐANG dùng – họ tự nhập).
     * Thời điểm dùng gần đây (dựa vào log DOSE_TAKEN).
     * Ghi chú dị ứng, chống chỉ định.
   * Export:

     * PDF đơn giản (offline) hoặc text để copy sang Zalo/Email.
   * Mục đích: **mang theo khi đi khám**, để bác sĩ có đầy đủ thông tin.

---

### C. Pro Timeline & Health Context

1. **“Episode” – lần ốm / đợt bệnh (không chẩn đoán)**

   * Thêm entity:

     ```text
     HealthEpisodeEntity(
       id,
       title,            // "Đợt sốt tháng 3 của bé Na"
       memberId,
       startDate,
       endDate?,
       notes
     )
     ```

   * Mỗi `DOSE_TAKEN` có thể gắn vào 1 episode.

   * UI:

     * Trong History, user có thể tạo “Đợt bệnh”:

       * Ghi chú triệu chứng (“sốt ~38.5, sổ mũi…”).
       * Gắn các lần dùng thuốc trong khoảng ngày đó.
     * Xem lại:

       * Timeline: lời nhắc “đợt trước đã dùng những thuốc gì, phản ứng ra sao (user tự ghi)”.

   > Không xử lý bệnh, không gợi pháp đồ – chỉ là nhật ký thông minh theo “đợt”.

2. **Filter & Insight mạnh hơn**

   * Trong History:

     * Filter theo:

       * Thành viên.
       * Nhóm thuốc.
       * Household.
       * Episode.
     * Export CSV/PDF cho bác sĩ (offline).

---

### D. Safety Layer (An toàn & cảnh báo)

An toàn là điểm **cực nhạy**, v2 chỉ nên ở mức “flag gợi ý kiểm tra lại”, tuyệt đối không làm như hệ thống clinical full.

1. **Allergy & caution profile cho từng thành viên**

   * Thêm:

     ```text
     AllergyEntity(
       id,
       memberId,
       substanceName,  // "Penicillin", "NSAID"
       notes
     )
     ```

     * bảng `DrugIngredientEntity` / `DrugSubstanceTag`:

     - Liên kết thuốc với tag: `penicillin`, `NSAID`, `sulfonamide`, etc.

   * Khi user thêm thuốc mới hoặc thêm log “Đã dùng”:

     * Nếu **member có allergy** trùng với `interactionTags` của thuốc:

       * Show banner:
         “Thuốc này có thể không phù hợp với dị ứng đã lưu của [Bé Na].
         Vui lòng kiểm tra lại với bác sĩ/DS.”

   > Câu chữ bắt buộc: **“có thể / vui lòng kiểm tra lại với bác sĩ”** – không khẳng định chính xác.

2. **Cảnh báo trùng hoạt chất / trùng nhóm**

   * Khi user ghi nhận “Đã dùng thuốc” cho 1 thành viên:

     * Check trong `UsageLog` 24–48h gần đây:

       * Có thuốc khác cùng `activeIngredient` không?
     * Nếu có:

       * Hiện warning:
         “Trong vòng 24 giờ qua, [Bé Na] cũng đã dùng thuốc khác chứa [Paracetamol].
         Vui lòng kiểm tra tổng liều và hỏi lại bác sĩ nếu cần.”

   > Không tính liều, không so liều mg/kg, chỉ: “cùng loại hoạt chất, hãy cẩn thận”.

3. **“Nhạy cảm cao” – Flag thuốc đặc biệt**

   * Một số nhóm: kháng sinh, corticoid, thuốc chống đông…
   * `warningLevel = HIGH` → UI:

     * Trong chi tiết thuốc:

       * Banner đỏ nhạt:
         “Thuốc thuộc nhóm cần thận trọng. Vui lòng chỉ dùng theo chỉ định của bác sĩ.”

---

### E. Collaboration & Multi-device (không backend trả phí)

Không có server riêng, nhưng vẫn có “chia sẻ”:

1. **Backup/Restore nâng cao (nội bộ gia đình)** – v2

   * Dù bạn bảo v1 bỏ backup, v2 có thể:

     * Export file **mã hóa** (JSON + AES) → user tự lưu vào Drive/USB.
     * Import file trên máy khác → share tủ thuốc cho người thân.
   * Flow:

     * Settings → “Sao lưu dữ liệu tủ thuốc” → tạo file `.ttbackup`.

     * Settings → “Khôi phục từ file” → chọn file → import.

   > Tất cả local, không phải cloud riêng, không tốn chi phí vận hành.

2. **“Chia sẻ đọc-only”**

   * Export snapshot tủ thuốc (không history) thành:

     * PDF / HTML đơn giản → gửi cho người nhà:

       * “Danh sách tủ thuốc nhà mình” để mọi người biết đang có gì.

---

### F. UI/UX “đồ sộ” hơn

1. **Theme & Skin “Tủ kính”**

   * 2–3 profile:

     * “Tủ kính hiện đại” – glassmorphism, icon phẳng.
     * “Tủ gỗ cổ điển” – card màu nâu ấm, thanh tủ giống gỗ.
     * “Tủ mini travel” – compact, phù hợp mobile nhỏ.
   * Setting:

     * Cho phép chọn theme cho **Home** & **Group**.

2. **Widget màn hình chính**

   * Widget 1×1 / 2×2:

     * Hiển thị:

       * Đếm ngược thuốc sắp hết hạn.
       * Nút “Ghi nhận đã dùng gần đây” (mở nhanh app vào bottom sheet last medicine).
   * Widget 4×2:

     * Danh sách 3–5 thuốc “hay dùng gần đây”.

3. **Search pro**

   * Thanh search global:

     * Search theo:

       * Tên thuốc.
       * Hoạt chất (monograph).
       * Nhóm.
       * Thành viên (thuốc gắn với “Bé Na”).
   * Advanced filter:

     * Chip: “Kê đơn”, “Không kê đơn”, “Dùng được cho trẻ em”.

---

### G. AI Layer (offline/online-free, vẫn an toàn)

> Đây là phần “xa hơn 1 chút”, nhưng là linh hồn cho bản “đồ sộ”.

1. **AI giải thích dược thư dễ hiểu**

   * Nguồn: nội dung dược thư **do bạn cung cấp** (trong app).
   * AI (on-device hoặc LLM free-tier, nếu sau này có):

     * Chỉ được phép **tóm tắt / paraphrase** nội dung đó, không tự suy đoán thêm.
   * UI:

     * Tab “Giải thích dễ hiểu”:

       * “Đây là phiên bản tóm tắt, dùng ngôn ngữ đơn giản hơn để bạn hiểu thuốc.
         Thông tin không thay thế tư vấn y tế, hãy hỏi bác sĩ khi cần.”

2. **AI hỗ trợ chuẩn bị câu hỏi cho bác sĩ**

   * Người dùng nhập:

     * Những thuốc đang dùng (app tự gợi).
     * Lo lắng / triệu chứng tự mô tả (text).
   * AI giúp:

     * Đưa ra danh sách **câu hỏi gợi ý** để hỏi bác sĩ:

       * “Thuốc X có cần dùng lâu dài không?”
       * “Nếu quên 1 liều thì xử lý thế nào?” (chung chung).
   * Không được trả lời: “Bạn nên dùng thuốc gì / liều bao nhiêu”.

3. **AI assistant trong History** (v2.5+)

   * Hỏi: “Trong 3 tháng gần đây gia đình dùng thuốc gì nhiều nhất?”
     → Dùng dữ liệu History để trả lời (thuần thống kê).
   * Hỏi: “Thuốc nào trong tủ của mình là kháng sinh?”
     → Dựa trên `DrugMonograph.therapeuticClass`, `warningLevel`.

---

## 11. Roadmap đề xuất (v1 → v2 → v2.5)

### 11.1. v1 – Đã phác xong

* Inventory cơ bản, nhóm thuốc.
* Home tủ kính.
* Thêm thuốc (flow).
* Chi tiết + “Ghi nhận đã dùng”.
* History với overview, chart, top, expiring, recent.
* Settings skeleton.

### 11.2. v2 – “Smart Cabinet”

Ưu tiên:

1. **Safety & profile**

   * Allergy profile per member.
   * Tag thành phần thuốc & cảnh báo trùng hoạt chất.
   * Banner cảnh báo khi log dùng thuốc có nguy cơ.

2. **Episode & Visit Prep**

   * HealthEpisodeEntity + UI đơn giản.
   * Gắn DOSE_TAKEN vào episode.
   * Export “Danh sách thuốc đang dùng” + “Episode note” thành PDF.

3. **Batch operations & multi-household**

   * Multi-household + multi-cabinet.
   * Chọn nhiều thuốc để bỏ hết hạn / gộp.

4. **Dược thư v2**

   * Mở rộng schema dược thư, viewer 2 mode (chuyên môn vs dễ hiểu – chưa cần AI, chỉ chia layout).

### 11.3. v2.5 – “Pro & AI assist”

1. **Widget màn hình chính**
2. **Search pro + filter nâng cao**
3. **Backup/Restore mã hoá + chia sẻ snapshot**
4. **AI Tóm tắt dược thư + gợi ý câu hỏi hỏi bác sĩ** (hoàn toàn dựa trên data có sẵn)

---

Nếu bạn muốn, mình có thể đi thêm 1 bước nữa:
👉 bóc riêng **v2.0** thành checklist task (dev-task-level) cho từng phần: Data, Domain, UI – kiểu như cho Trello/Jira, để bạn “quăng” cho AI dev thực thi dần.







Rồi, chơi bản **Tủ Thuốc Pro – v2+ / vision “endgame”** luôn, không rón rén nữa 😎
Mọi thứ dưới đây đều bám vào 3 nguyên tắc:

* Không thay thế bác sĩ.
* Không dùng backend/ API trả phí.
* Vẫn logic, làm được (dù có cái để cho “tương lai gần”).

---

# 10. Tủ Thuốc v2+ – “Smart Medicine Cabinet”

## 10.1. Triết lý v2

* v1: **“Bản đồ & nhật ký tủ thuốc”** – biết nhà có gì, ở đâu, đã dùng như thế nào.
* v2+: nâng lên thành **“Smart Cabinet”**:

  * Thông minh về tồn kho, hạn dùng.
  * Hiểu cơ bản về thành phần thuốc.
  * Biết bối cảnh gia đình (ai dị ứng gì, đang uống gì).
  * Hỗ trợ chuẩn bị câu hỏi & thông tin khi đi khám bác sĩ.

> Vẫn không chẩn đoán bệnh, không kê đơn – chỉ giúp **quản lý thuốc & thông tin tốt hơn**.

---

## 10.2. Các trụ cột v2

### A. Smart Inventory & Multi-tủ

1. **Multi-household / multi-cabinet**

   * Không chỉ “Tủ thuốc gia đình” mà có:

     * Tủ nhà chính.
     * Tủ ở nhà bố mẹ.
     * Tủ ở phòng khám riêng / công ty.
   * Thêm entity:

     * `HouseholdEntity(id, name, address?, notes?)`
   * Mỗi `Cabinet` thuộc 1 `Household`.
   * UI:

     * Trên Home có dropdown “Nhà hiện tại”: `Nhà mình`, `Nhà bố mẹ`, `Công ty`.
     * Mỗi nhà có tủ kính riêng.

2. **Batch operations (tác vụ hàng loạt)**

   * Dọn tủ 1 lần có thể:

     * Tick nhiều thuốc → “Đánh dấu đã bỏ hết hạn”.
     * Tick nhiều thuốc → “Gộp thành 1 dòng” (2 hộp cùng loại).
   * UI:

     * Long-press vào thuốc → vào chế độ chọn nhiều → bottom bar:

       * “Bỏ hết hạn”.
       * “Gộp tồn kho” (nếu cùng hoạt chất/schema).

3. **Scan nhanh khi thêm thuốc**

   * v2 offline / free-tier:

     * Cho phép chụp ảnh vỏ hộp:

       * Lưu ảnh kèm medicine (để sau này nhìn lại).
       * OCR offline (on-device ML Kit / Tesseract) để đọc sơ `Paracetamol 500mg` → gợi sẵn tên & hàm lượng (optional).
   * Nếu sau này có backend:

     * Dùng barcode/QR để lookup mã thuốc từ nguồn chuẩn (VN/WHO) – nhưng trong spec vẫn để “tương lai”.

---

### B. Deep Drug Reference & Knowledge (Dược thư nâng cao)

1. **Dược thư chi tiết (DrugMonograph v2)**
   Mở rộng `DrugMonographEntity`:

   ```text
   - activeIngredient
   - brandExamples        (các tên thương mại phổ biến)
   - indicationsSummary   (chỉ định)
   - contraindications    (chống chỉ định chính)
   - pregnancyLactation   (mang thai/cho con bú – chỉ ở mức cảnh báo chung)
   - pediatricNotes       (ghi chú cho trẻ em – KHÔNG tự tính liều)
   - elderlyNotes         (người cao tuổi)
   - doseNotes            (nguyên tắc liều – mức tổng quát: “tuân theo chỉ định bác sĩ…” + dạng câu chung)
   - interactionTags      (nhóm tương tác cơ bản, ví dụ: “NSAID”, “Anticoagulant”)
   - storageNotes         (bảo quản)
   - warningLevel         (LOW/MEDIUM/HIGH – dựa trên độ “nhạy cảm” của thuốc: kháng sinh, corticoid,…)
   ```

   > Nội dung lấy từ nguồn uy tín, gói vào app hoặc tải 1 lần về (JSON), **không tự bịa**.

2. **Viewer dược thư pro**

   * Tab riêng “Dược thư”:

     * Tìm theo hoạt chất, tên thương mại, nhóm tác dụng.
   * Màn chi tiết:

     * Khu vực **“Ngôn ngữ chuyên môn”** (text chuẩn dược thư).
     * Khu vực **“Giải thích dễ hiểu”** (AI layer v2 – xem bên dưới).

3. **“Chuẩn bị cho lần đi khám” (Visit Prep)**

   * Tính năng: user chọn thuốc đang dùng → app tạo **bản tóm tắt**:

     * Danh sách thuốc (tên, hàm lượng, liều hiện user ĐANG dùng – họ tự nhập).
     * Thời điểm dùng gần đây (dựa vào log DOSE_TAKEN).
     * Ghi chú dị ứng, chống chỉ định.
   * Export:

     * PDF đơn giản (offline) hoặc text để copy sang Zalo/Email.
   * Mục đích: **mang theo khi đi khám**, để bác sĩ có đầy đủ thông tin.

---

### C. Pro Timeline & Health Context

1. **“Episode” – lần ốm / đợt bệnh (không chẩn đoán)**

   * Thêm entity:

     ```text
     HealthEpisodeEntity(
       id,
       title,            // "Đợt sốt tháng 3 của bé Na"
       memberId,
       startDate,
       endDate?,
       notes
     )
     ```

   * Mỗi `DOSE_TAKEN` có thể gắn vào 1 episode.

   * UI:

     * Trong History, user có thể tạo “Đợt bệnh”:

       * Ghi chú triệu chứng (“sốt ~38.5, sổ mũi…”).
       * Gắn các lần dùng thuốc trong khoảng ngày đó.
     * Xem lại:

       * Timeline: lời nhắc “đợt trước đã dùng những thuốc gì, phản ứng ra sao (user tự ghi)”.

   > Không xử lý bệnh, không gợi pháp đồ – chỉ là nhật ký thông minh theo “đợt”.

2. **Filter & Insight mạnh hơn**

   * Trong History:

     * Filter theo:

       * Thành viên.
       * Nhóm thuốc.
       * Household.
       * Episode.
     * Export CSV/PDF cho bác sĩ (offline).

---

### D. Safety Layer (An toàn & cảnh báo)

An toàn là điểm **cực nhạy**, v2 chỉ nên ở mức “flag gợi ý kiểm tra lại”, tuyệt đối không làm như hệ thống clinical full.

1. **Allergy & caution profile cho từng thành viên**

   * Thêm:

     ```text
     AllergyEntity(
       id,
       memberId,
       substanceName,  // "Penicillin", "NSAID"
       notes
     )
     ```

     * bảng `DrugIngredientEntity` / `DrugSubstanceTag`:

     - Liên kết thuốc với tag: `penicillin`, `NSAID`, `sulfonamide`, etc.

   * Khi user thêm thuốc mới hoặc thêm log “Đã dùng”:

     * Nếu **member có allergy** trùng với `interactionTags` của thuốc:

       * Show banner:
         “Thuốc này có thể không phù hợp với dị ứng đã lưu của [Bé Na].
         Vui lòng kiểm tra lại với bác sĩ/DS.”

   > Câu chữ bắt buộc: **“có thể / vui lòng kiểm tra lại với bác sĩ”** – không khẳng định chính xác.

2. **Cảnh báo trùng hoạt chất / trùng nhóm**

   * Khi user ghi nhận “Đã dùng thuốc” cho 1 thành viên:

     * Check trong `UsageLog` 24–48h gần đây:

       * Có thuốc khác cùng `activeIngredient` không?
     * Nếu có:

       * Hiện warning:
         “Trong vòng 24 giờ qua, [Bé Na] cũng đã dùng thuốc khác chứa [Paracetamol].
         Vui lòng kiểm tra tổng liều và hỏi lại bác sĩ nếu cần.”

   > Không tính liều, không so liều mg/kg, chỉ: “cùng loại hoạt chất, hãy cẩn thận”.

3. **“Nhạy cảm cao” – Flag thuốc đặc biệt**

   * Một số nhóm: kháng sinh, corticoid, thuốc chống đông…
   * `warningLevel = HIGH` → UI:

     * Trong chi tiết thuốc:

       * Banner đỏ nhạt:
         “Thuốc thuộc nhóm cần thận trọng. Vui lòng chỉ dùng theo chỉ định của bác sĩ.”

---

### E. Collaboration & Multi-device (không backend trả phí)

Không có server riêng, nhưng vẫn có “chia sẻ”:

1. **Backup/Restore nâng cao (nội bộ gia đình)** – v2

   * Dù bạn bảo v1 bỏ backup, v2 có thể:

     * Export file **mã hóa** (JSON + AES) → user tự lưu vào Drive/USB.
     * Import file trên máy khác → share tủ thuốc cho người thân.
   * Flow:

     * Settings → “Sao lưu dữ liệu tủ thuốc” → tạo file `.ttbackup`.

     * Settings → “Khôi phục từ file” → chọn file → import.

   > Tất cả local, không phải cloud riêng, không tốn chi phí vận hành.

2. **“Chia sẻ đọc-only”**

   * Export snapshot tủ thuốc (không history) thành:

     * PDF / HTML đơn giản → gửi cho người nhà:

       * “Danh sách tủ thuốc nhà mình” để mọi người biết đang có gì.

---

### F. UI/UX “đồ sộ” hơn

1. **Theme & Skin “Tủ kính”**

   * 2–3 profile:

     * “Tủ kính hiện đại” – glassmorphism, icon phẳng.
     * “Tủ gỗ cổ điển” – card màu nâu ấm, thanh tủ giống gỗ.
     * “Tủ mini travel” – compact, phù hợp mobile nhỏ.
   * Setting:

     * Cho phép chọn theme cho **Home** & **Group**.

2. **Widget màn hình chính**

   * Widget 1×1 / 2×2:

     * Hiển thị:

       * Đếm ngược thuốc sắp hết hạn.
       * Nút “Ghi nhận đã dùng gần đây” (mở nhanh app vào bottom sheet last medicine).
   * Widget 4×2:

     * Danh sách 3–5 thuốc “hay dùng gần đây”.

3. **Search pro**

   * Thanh search global:

     * Search theo:

       * Tên thuốc.
       * Hoạt chất (monograph).
       * Nhóm.
       * Thành viên (thuốc gắn với “Bé Na”).
   * Advanced filter:

     * Chip: “Kê đơn”, “Không kê đơn”, “Dùng được cho trẻ em”.

---

### G. AI Layer (offline/online-free, vẫn an toàn)

> Đây là phần “xa hơn 1 chút”, nhưng là linh hồn cho bản “đồ sộ”.

1. **AI giải thích dược thư dễ hiểu**

   * Nguồn: nội dung dược thư **do bạn cung cấp** (trong app).
   * AI (on-device hoặc LLM free-tier, nếu sau này có):

     * Chỉ được phép **tóm tắt / paraphrase** nội dung đó, không tự suy đoán thêm.
   * UI:

     * Tab “Giải thích dễ hiểu”:

       * “Đây là phiên bản tóm tắt, dùng ngôn ngữ đơn giản hơn để bạn hiểu thuốc.
         Thông tin không thay thế tư vấn y tế, hãy hỏi bác sĩ khi cần.”

2. **AI hỗ trợ chuẩn bị câu hỏi cho bác sĩ**

   * Người dùng nhập:

     * Những thuốc đang dùng (app tự gợi).
     * Lo lắng / triệu chứng tự mô tả (text).
   * AI giúp:

     * Đưa ra danh sách **câu hỏi gợi ý** để hỏi bác sĩ:

       * “Thuốc X có cần dùng lâu dài không?”
       * “Nếu quên 1 liều thì xử lý thế nào?” (chung chung).
   * Không được trả lời: “Bạn nên dùng thuốc gì / liều bao nhiêu”.

3. **AI assistant trong History** (v2.5+)

   * Hỏi: “Trong 3 tháng gần đây gia đình dùng thuốc gì nhiều nhất?”
     → Dùng dữ liệu History để trả lời (thuần thống kê).
   * Hỏi: “Thuốc nào trong tủ của mình là kháng sinh?”
     → Dựa trên `DrugMonograph.therapeuticClass`, `warningLevel`.

---

## 11. Roadmap đề xuất (v1 → v2 → v2.5)

### 11.1. v1 – Đã phác xong

* Inventory cơ bản, nhóm thuốc.
* Home tủ kính.
* Thêm thuốc (flow).
* Chi tiết + “Ghi nhận đã dùng”.
* History với overview, chart, top, expiring, recent.
* Settings skeleton.

### 11.2. v2 – “Smart Cabinet”

Ưu tiên:

1. **Safety & profile**

   * Allergy profile per member.
   * Tag thành phần thuốc & cảnh báo trùng hoạt chất.
   * Banner cảnh báo khi log dùng thuốc có nguy cơ.

2. **Episode & Visit Prep**

   * HealthEpisodeEntity + UI đơn giản.
   * Gắn DOSE_TAKEN vào episode.
   * Export “Danh sách thuốc đang dùng” + “Episode note” thành PDF.

3. **Batch operations & multi-household**

   * Multi-household + multi-cabinet.
   * Chọn nhiều thuốc để bỏ hết hạn / gộp.

4. **Dược thư v2**

   * Mở rộng schema dược thư, viewer 2 mode (chuyên môn vs dễ hiểu – chưa cần AI, chỉ chia layout).

### 11.3. v2.5 – “Pro & AI assist”

1. **Widget màn hình chính**
2. **Search pro + filter nâng cao**
3. **Backup/Restore mã hoá + chia sẻ snapshot**
4. **AI Tóm tắt dược thư + gợi ý câu hỏi hỏi bác sĩ** (hoàn toàn dựa trên data có sẵn)

---

Nếu bạn muốn, mình có thể đi thêm 1 bước nữa:
👉 bóc riêng **v2.0** thành checklist task (dev-task-level) cho từng phần: Data, Domain, UI – kiểu như cho Trello/Jira, để bạn “quăng” cho AI dev thực thi dần.

---

# 🧩 Tổng quan v2.0 – Các EPIC chính

1. **EPIC A – Safety & Profile**

   * Allergy per member + tag hoạt chất thuốc + cảnh báo trùng hoạt chất.
2. **EPIC B – Episode & Visit Prep**

   * Đợt bệnh (episode) + gắn log dùng thuốc + xuất tóm tắt cho bác sĩ.
3. **EPIC C – Multi-household & Batch Ops**

   * Nhiều “nhà”, nhiều tủ; chọn nhiều thuốc để bỏ/gộp.
4. **EPIC D – Dược thư v2 (Deep Drug Reference)**

   * Schema dược thư mới + viewer 2 vùng (chuyên môn / dễ hiểu).

Mình sẽ viết task dạng:

* `A-D1`: EPIC A – Data task 1
* `A-G1`: EPIC A – Domain (service/repo)
* `A-U1`: EPIC A – UI task

Bạn có thể đưa nguyên block nào đó cho AI trong Cursor/Trello làm.

---

## EPIC A – Safety & Profile (Allergy, tag hoạt chất, cảnh báo)

### A. Data layer

**A-D1. Thêm entity Allergy**

* [ ] Tạo `AllergyEntity` trong `data/local/entity/AllergyEntity.kt`:

  * `id: Long @PrimaryKey(autoGenerate = true)`
  * `memberId: Long`
  * `substanceName: String`  (vd: "Penicillin", "NSAID")
  * `severity: Int` (0–2: nhẹ/vừa/nặng – optional)
  * `notes: String?`
* [ ] Tạo `AllergyDao`:

  * `getByMember(memberId: Long): Flow<List<AllergyEntity>>`
  * `insert/update/delete`
* [ ] Thêm vào `AppDatabase` + migration nếu cần.

---

**A-D2. Thêm tagging thành phần/tính chất thuốc**

* [ ] Tạo entity `DrugTagEntity` (bảng tag):

  * `id: String` (vd: `"penicillin"`, `"nsaid"`, `"anticoagulant"`)
  * `label: String` (text hiển thị)
  * `description: String?`
* [ ] Tạo bảng join `MedicineTagCrossRef`:

  * `medicineId: Long`
  * `tagId: String`
* [ ] Tạo `DrugTagDao`:

  * `getTagsForMedicine(medicineId)`
  * `getMedicinesWithTag(tagId)`
* [ ] Seed dữ liệu tag cơ bản (file JSON seed, ví dụ mapping Paracetamol → `"analgesic"`, Amoxicillin → `"penicillin"`).

---

**A-D3. Mở rộng `UsageLog` nếu cần**

* (Optional) Thêm field `episodeId: Long?` vào `UsageLogEntity` để reuse sau ở EPIC B (episode).
  (Nếu muốn tách thì để ở B-D1 cũng được).

---

### B. Domain layer

**A-G1. AllergyRepository**

* [ ] Tạo `AllergyRepository`:

  * `getAllergiesForMember(memberId): Flow<List<AllergyEntity>>`
  * `upsertAllergy()`, `deleteAllergy()`.
* [ ] Sử dụng dưới `feature/settings` / `feature/profile` để quản lý allergy của từng thành viên.

---

**A-G2. DrugTagRepository**

* [ ] Tạo `DrugTagRepository`:

  * `getTagsForMedicine(medicineId): Flow<List<DrugTagEntity>>`
  * `getMedicineTagsMap(medicineIds: List<Long>): Flow<Map<Long, List<DrugTagEntity>>>`
* [ ] Hàm helper:

  * `medicineHasTag(medicineId, tagId)`.

---

**A-G3. SafetyRuleEngine (simple)**

* [ ] Tạo class `SafetyRuleEngine` trong `domain/service`:

  * Input:

    * `memberAllergies: List<AllergyEntity>`
    * `medicineTags: List<DrugTagEntity>`
    * (Optional) lịch sử DOSE_TAKEN 24–48h gần đây.
  * Output:

    * List cảnh báo dạng `SafetyWarning`:

      ```kotlin
      data class SafetyWarning(
          val type: SafetyWarningType,
          val message: String,
          val level: WarningLevel
      )

      enum class SafetyWarningType {
          ALLERGY_POTENTIAL,
          DUPLICATE_ACTIVE_INGREDIENT,
          HIGH_RISK_DRUG
      }

      enum class WarningLevel { INFO, CAUTION, DANGER }
      ```
* [ ] Implement rule cơ bản:

  * Nếu `memberAllergies` có allergy trùng với tag của thuốc → tạo `ALLERGY_POTENTIAL`.
  * Nếu thuốc có `warningLevel = HIGH` (từ DrugMonograph) → tạo `HIGH_RISK_DRUG`.
  * Nếu trong 24h member đã dùng thuốc khác có cùng `activeIngredient`/tag → tạo `DUPLICATE_ACTIVE_INGREDIENT`.

---

### C. UI layer

**A-U1. Màn cấu hình allergy cho từng thành viên**

* [ ] `MemberDetailScreen` hoặc `MemberAllergyScreen`:

  * List allergy hiện tại của member.
  * Nút “Thêm dị ứng”:

    * TextField `substanceName` (gợi ý từ list tag: penicillin, NSAID,…).
    * Dropdown `severity`.
    * Notes.
  * Cho phép xoá/sửa.

---

**A-U2. Hiển thị cảnh báo khi log “Đã dùng”**

* [ ] Trong `MedicineDetailViewModel.confirmLogDose()`:

  * Trước khi gọi `logDoseTaken`:

    * Load `memberAllergies` & `medicineTags`.
    * Gọi `SafetyRuleEngine.evaluate(...)`.
  * Nếu có cảnh báo mức CAUTION/DANGER:

    * Hiện dialog:

      * Tiêu đề: “Kiểm tra lại trước khi dùng”.
      * Nội dung: list cảnh báo.
      * Button:

        * “Tôi sẽ kiểm tra lại với bác sĩ” (cancel).
        * “Vẫn ghi nhận đã dùng” (proceed).
* [ ] Trong `MedicineDetailScreen`, hiển thị banner nhỏ khi thuốc có `warningLevel = HIGH`.

---

**A-U3. Badge cảnh báo trong danh sách thuốc**

* [ ] Ở `MedicineRowCard` (GroupCabinet):

  * Nếu thuốc có tag `HIGH_RISK` hoặc `warningLevel = HIGH`:

    * Hiển thị icon cảnh báo nhỏ (tam giác) + tooltip text “Thuốc cần thận trọng”.

---

## EPIC B – Episode & Visit Prep

### A. Data layer

**B-D1. EpisodeEntity & DAO**

* [ ] Tạo `HealthEpisodeEntity`:

  * `id: Long`
  * `memberId: Long`
  * `title: String`
  * `startDate: LocalDate`
  * `endDate: LocalDate?`
  * `notes: String?`
* [ ] `HealthEpisodeDao`:

  * `getEpisodesForMember(memberId): Flow<List<HealthEpisodeEntity>>`
  * `insert`, `update`, `delete`.
* [ ] Optional: Thêm `episodeId: Long?` vào `UsageLogEntity` (nếu chưa):

  * Migration: default null.

---

### B. Domain layer

**B-G1. EpisodeRepository**

* [ ] Hàm:

  * `getEpisodesForMember(memberId)`
  * `createEpisode()`, `updateEpisode()`, `closeEpisode()`.
* [ ] Hàm helper:

  * `attachLogsToEpisode(episodeId, logIds: List<Long>)`
  * hoặc `auto-attach` dựa trên date range và member.

---

**B-G2. VisitPrepGenerator**

* [ ] Class `VisitPrepGenerator` trong `domain/service`:

  * Input:

    * Member.
    * List episodes (optional).
    * Lịch sử thuốc đang dùng `DOSE_TAKEN` trong X ngày / X tháng.
    * Danh sách thuốc **được đánh dấu “đang dùng đều”** (bạn có thể thêm cờ `isLongTerm = Boolean` trong Inventory hoặc Medicines).
  * Output:

    * `VisitPrepReport`:

      ```kotlin
      data class VisitPrepReport(
          val memberName: String,
          val currentDate: LocalDate,
          val activeMedicines: List<VisitPrepMedicine>,
          val episodes: List<VisitPrepEpisodeSummary>,
          val notes: String?
      )

      data class VisitPrepMedicine(
          val name: String,
          val strength: String?,
          val typicalDose: String?,  // user nhập tay
          val lastTakenAt: LocalDateTime?
      )
      ```
* [ ] Không tự tính liều, chỉ lấy liều user tự khai báo + lịch sử.

---

### C. UI layer

**B-U1. Episode management UI**

* [ ] Tab trong `History` hoặc màn riêng `EpisodeListScreen`:

  * List episode cho 1 member.
  * Card:

    * “Đợt sốt tháng 3 của bé Na · 03/03 – 08/03”.
  * Nhấn → `EpisodeDetailScreen`:

    * Thông tin episode.
    * Ghi chú.
    * List log thuốc gắn với episode (lấy từ UsageLog).
    * Nút “Thêm log vào đợt này”: chọn log từ timeline.

---

**B-U2. Gán log vào episode lúc ghi nhận**

* [ ] Trong bottom sheet “Ghi nhận đã dùng”:

  * Nếu member có episode đang mở (`endDate = null`):

    * Hiển thị chip: “Gán vào đợt: [title]”.
  * Tích ✓ → `episodeId` được set khi `logDoseTaken`.

---

**B-U3. Visit Prep UI & export**

* [ ] `VisitPrepScreen`:

  * Chọn **thành viên**.
  * Chọn khoảng thời gian (3 tháng, 6 tháng).
  * (Optional) chọn episode liên quan.
  * Hiển thị bản tóm tắt:

    * Thuốc đang dùng đều.
    * Thuốc đã dùng trong X tháng gần đây.
    * Episode gần đây + ghi chú.
* [ ] Nút: “Xuất bản tóm tắt cho bác sĩ”:

  * Tạm thời: export ra text share sheet (sau nếu cần thì PDF).
  * Format: plain text đơn giản, có tiêu đề, danh sách.

---

## EPIC C – Multi-household & Batch Ops

### A. Data layer

**C-D1. HouseholdEntity & link với Cabinet**

* [ ] `HouseholdEntity`:

  * `id: Long`
  * `name: String`
  * `address: String?`
  * `notes: String?`
* [ ] Sửa `CabinetEntity`:

  * Thêm `householdId: Long` (default = 1 – nhà mặc định).
* [ ] Migration:

  * Tạo default household `id=1, name="Nhà của tôi"`.
  * Set mọi cabinet hiện có `householdId = 1`.

---

### B. Domain layer

**C-G1. HouseholdRepository**

* [ ] Hàm:

  * `getHouseholds(): Flow<List<HouseholdEntity>>`
  * `getCurrentHousehold(): Flow<HouseholdEntity>` (đọc từ DataStore).
  * `setCurrentHousehold(id: Long)`.
  * CRUD household.

---

### C. UI layer

**C-U1. Chọn Household trên Home**

* [ ] Trên `HomeScreen` (TopAppBar):

  * Thêm dropdown nhỏ:

    * “Nhà của tôi ▼”
    * Chọn nhà khác → `HomeViewModel` update current household.
* [ ] `HomeRepository.observeGroupSummaries()` nhận thêm param `householdId`:

  * Filter tất cả query theo household.

---

**C-U2. Batch selection trong GroupCabinet**

* [ ] Thêm chế độ **multi-select**:

  * Long-press `MedicineRowCard`:

    * `GroupCabinetViewModel` chuyển sang `selectionMode = true`.
    * Chọn nhiều thuốc (id list).
  * Bottom bar tạm thời nổi:

    * `Bỏ hết hạn`:

      * Với từng thuốc/chọn inventory logic → call `logExpiredDiscarded` cho các item hết hạn.
    * `Gộp tồn kho` (nếu cùng medicineId hoặc cùng nhóm):

      * Sum quantity vào 1 inventory item (có cùng cabinet?) – bạn define rule.

---

## EPIC D – Dược thư v2

### A. Data layer

**D-D1. Mở rộng DrugMonographEntity**

* [ ] Thêm fields:

  * `brandExamples: String?`
  * `contraindications: String?`
  * `pregnancyLactation: String?`
  * `pediatricNotes: String?`
  * `elderlyNotes: String?`
  * `doseNotes: String?` (chung, không liều chi tiết)
  * `storageNotes: String?`
  * `warningLevel: Int` (0–2).
  * `interactionTags: String?` (list tag dạng CSV hoặc JSON).
* [ ] Migration + cập nhật seed JSON.

---

### B. Domain layer

**D-G1. DrugReferenceRepository v2**

* [ ] Hàm:

  * `searchMonographs(query: String, filters: ...)`
  * `getMonograph(id: Long)`
* [ ] Helper:

  * `getWarningLevelForMedicine(medicineId)` (map từ monograph sang medicine).

---

### C. UI layer

**D-U1. DrugReferenceScreen v2**

* [ ] Tab mới trong app: “Dược thư”:

  * Search bar.
  * Filter: nhóm tác dụng, warning level (HIGH/MED).
  * List card: hoạt chất + nhóm.

---

**D-U2. MonographDetailScreen – 2 vùng**

* [ ] Vùng 1: “Thông tin chuyên môn”

  * Raw text dược thư (đã chuẩn).
* [ ] Vùng 2: “Giải thích dễ hiểu” (v2.5 mới dùng AI, v2.0 có thể để static):

  * Dùng copy được viết tay, hoặc simple rephrase offline.
* [ ] Banner safety:

  * Nếu `warningLevel = HIGH`: hiển thị cảnh báo.

---

## Cách dùng plan này với AI dev

* Mỗi EPIC = 1 “milestone” hoặc “Epic” trong Jira/Trello.
* Mỗi task A-D1, A-G2… = 1 “ticket” nhỏ:

  * Bạn copy nguyên mô tả + bảo AI:
    “Implement task A-D1 theo spec này, không phá kiến trúc hiện tại.”
* Làm theo thứ tự:

  1. **EPIC A** (Safety & Profile) – cực hữu ích & dễ show value.
  2. **EPIC D** (Dược thư v2) – nâng cấp content core.
  3. **EPIC B** (Episode & Visit Prep) – giá trị cho lần đi khám.
  4. **EPIC C** (Multi-household & Batch) – tiện cho power users.

Nếu bạn muốn, mình có thể:

* Viết sẵn **template 1 ticket Jira** (có “Goal, Acceptance Criteria, Out of Scope”) cho 1 task mẫu (ví dụ A-D1), để bạn standard hoá luôn cách mô tả task cho AI/team.

Ok, mình build luôn **HomeScreen hoàn chỉnh** cho app Tủ Thuốc theo kiểu tủ kính, có badge “X thuốc đã dùng 7 ngày qua” + bottom bar nhé 😎
Mình chia thành 3 phần:

1. Model + DAO + Repository cho Home
2. `HomeViewModel`
3. `HomeScreen` (UI tủ kính + bottom bar + FAB)

Bạn có thể copy từng khối vào project.

---

## 1. Model + DAO + Repository cho Home

### 1.1. UI model cho Home

**File gợi ý:** `feature/home/HomeModels.kt`

```kotlin
data class GroupSummaryUi(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorKey: String,
    val medicineCount: Int,
    val expiringSoonCount: Int,
    val recentlyUsedCount: Int
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val groups: List<GroupSummaryUi> = emptyList()
)
```

---

### 1.2. DAO – các query tổng hợp theo nhóm

#### 1) `MedicineGroupDao` – lấy danh sách nhóm

```kotlin
@Dao
interface MedicineGroupDao {

    @Query("SELECT * FROM medicine_groups ORDER BY label")
    fun getAllGroupsFlow(): Flow<List<MedicineGroupEntity>>
}
```

*(Giả sử entity `medicine_groups` bạn đã có: `id`, `label`, `iconKey`, `colorKey`…)*

---

#### 2) `MedicineDao` – số thuốc trong mỗi nhóm

```kotlin
data class GroupMedicineCountRow(
    val groupId: String,
    val count: Int
)

@Dao
interface MedicineDao {

    // ... các hàm khác

    @Query("""
        SELECT groupId AS groupId,
               COUNT(DISTINCT id) AS count
        FROM medicines
        GROUP BY groupId
    """)
    fun getMedicineCountsByGroup(): Flow<List<GroupMedicineCountRow>>
}
```

---

#### 3) `InventoryDao` – số thuốc sắp hết hạn trong từng nhóm

```kotlin
data class GroupExpiringCountRow(
    val groupId: String,
    val count: Int
)

@Dao
interface InventoryDao {

    // ... getExpiringSoon, getById, update đã có

    @Query("""
        SELECT m.groupId AS groupId,
               COUNT(DISTINCT m.id) AS count
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        WHERE i.expiryDate IS NOT NULL
          AND i.expiryDate <= :toDate
        GROUP BY m.groupId
    """)
    fun getExpiringCountsByGroup(
        toDate: String // "YYYY-MM-DD"
    ): Flow<List<GroupExpiringCountRow>>
}
```

---

#### 4) `UsageLogDao` – số thuốc đã được dùng (ít nhất 1 lần) trong 7 ngày qua theo nhóm

```kotlin
data class GroupRecentUsageCountRow(
    val groupId: String,
    val medicineCount: Int
)

@Dao
interface UsageLogDao {

    // ... các query history khác

    @Query("""
        SELECT m.groupId AS groupId,
               COUNT(DISTINCT u.medicineId) AS medicineCount
        FROM usage_logs u
        JOIN medicines m ON m.id = u.medicineId
        WHERE u.actionType = 'DOSE_TAKEN'
          AND u.at >= :fromIso
        GROUP BY m.groupId
    """)
    fun getGroupRecentUsageCountsSince(
        fromIso: String // LocalDateTime.toString()
    ): Flow<List<GroupRecentUsageCountRow>>
}
```

---

### 1.3. HomeRepository – gom data cho HomeScreen

**File:** `feature/home/HomeRepository.kt`

```kotlin
interface HomeRepository {
    fun observeGroupSummaries(): Flow<List<GroupSummaryUi>>
}
```

**Impl:** `feature/home/HomeRepositoryImpl.kt`

```kotlin
class HomeRepositoryImpl @Inject constructor(
    private val medicineGroupDao: MedicineGroupDao,
    private val medicineDao: MedicineDao,
    private val inventoryDao: InventoryDao,
    private val usageLogDao: UsageLogDao
) : HomeRepository {

    override fun observeGroupSummaries(): Flow<List<GroupSummaryUi>> {
        val groupsFlow = medicineGroupDao.getAllGroupsFlow()

        val medCountsFlow = medicineDao.getMedicineCountsByGroup()

        val toDate = LocalDate.now().plusDays(30).toString()
        val expiringFlow = inventoryDao.getExpiringCountsByGroup(toDate)

        val fromIso = LocalDateTime.now().minusDays(7).toString()
        val recentUsageFlow = usageLogDao.getGroupRecentUsageCountsSince(fromIso)

        return combine(
            groupsFlow,
            medCountsFlow,
            expiringFlow,
            recentUsageFlow
        ) { groups, medCounts, expCounts, recentCounts ->
            val medMap = medCounts.associateBy { it.groupId }
            val expMap = expCounts.associateBy { it.groupId }
            val recentMap = recentCounts.associateBy { it.groupId }

            groups.map { g ->
                val medCount = medMap[g.id]?.count ?: 0
                val expCount = expMap[g.id]?.count ?: 0
                val recent = recentMap[g.id]?.medicineCount ?: 0

                GroupSummaryUi(
                    id = g.id,
                    label = g.label,
                    iconKey = g.iconKey,
                    colorKey = g.colorKey,
                    medicineCount = medCount,
                    expiringSoonCount = expCount,
                    recentlyUsedCount = recent
                )
            }
        }
    }
}
```

> Ở đây mình cố tình để logic “thông minh” ở Repository, ViewModel chỉ đọc `Flow<List<GroupSummaryUi>>`.

---

## 2. HomeViewModel

**File:** `feature/home/HomeViewModel.kt`

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        viewModelScope.launch {
            homeRepository.observeGroupSummaries()
                .onStart { _uiState.update { it.copy(isLoading = true) } }
                .collect { groups ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        groups = groups
                    )
                }
        }
    }
}
```

---

## 3. HomeScreen – Tủ kính + bottom bar + FAB

Giờ là phần “mặt tiền” đẹp 😌

* Tủ kính = 1 **Box/Card lớn** với nền glassy + `LazyVerticalGrid` 2 cột cho các group.
* Mỗi group = “ngăn tủ” (`GroupCabinetTile`).
* Dưới cùng = **floating bottom bar** (Home / Lịch sử / Cài đặt).
* FAB `+` để thêm thuốc.

### 3.1. Enum bottom nav

**File:** `feature/home/HomeNav.kt`

```kotlin
enum class HomeDestination {
    HOME,
    HISTORY,
    SETTINGS
}
```

---

### 3.2. HomeScreen tổng

**File:** `feature/home/HomeScreen.kt`

```kotlin
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    currentDestination: HomeDestination = HomeDestination.HOME,
    onGroupClick: (String) -> Unit,
    onAddMedicineClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tủ thuốc gia đình") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMedicineClick
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Thêm thuốc")
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            FloatingBottomBar(
                current = currentDestination,
                onHomeClick = { /* đang ở home, có thể scroll top */ },
                onHistoryClick = onHistoryClick,
                onSettingsClick = onSettingsClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                if (state.groups.isEmpty()) {
                    EmptyHomeHint()
                } else {
                    HomeCabinet(
                        groups = state.groups,
                        onGroupClick = onGroupClick
                    )
                }
            }
        }
    }
}
```

---

### 3.3. Tủ kính – `HomeCabinet`

```kotlin
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeCabinet(
    groups: List<GroupSummaryUi>,
    onGroupClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Chạm vào từng ngăn tủ để xem các thuốc bên trong.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(12.dp)
        ) {
            // tủ kính: grid 2 cột các ngăn
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(groups, key = { it.id }) { group ->
                    GroupCabinetTile(
                        group = group,
                        onClick = { onGroupClick(group.id) }
                    )
                }
            }
        }
    }
}
```

---

### 3.4. Card group – “ngăn tủ kính”

```kotlin
@Composable
private fun GroupCabinetTile(
    group: GroupSummaryUi,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    val hasRecent = group.recentlyUsedCount > 0
    val borderColor = if (hasRecent) {
        primary.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Tiêu đề ngăn tủ
            Text(
                text = group.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Dòng stats
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${group.medicineCount} thuốc",
                    style = MaterialTheme.typography.bodySmall
                )

                if (group.expiringSoonCount > 0) {
                    Text(
                        text = "${group.expiringSoonCount} thuốc sắp hết hạn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (group.recentlyUsedCount > 0) {
                    Text(
                        text = "${group.recentlyUsedCount} thuốc đã được dùng trong 7 ngày qua",
                        style = MaterialTheme.typography.bodySmall,
                        color = primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Thanh “kính” gợi cảm giác ngăn tủ
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f)
                            )
                        )
                    )
            )
        }
    }
}
```

*(Nếu bạn có system `iconKey` → biểu tượng riêng cho nhóm, có thể thêm 1 `Icon` nhỏ ở góc trên phải.)*

---

### 3.5. Home rỗng – gợi user thêm thuốc

```kotlin
@Composable
private fun EmptyHomeHint() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MedicalServices,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Tủ thuốc của bạn đang trống.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Hãy nhấn nút “+” để thêm những thuốc đầu tiên vào tủ.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
```

---

### 3.6. Floating bottom bar

```kotlin
@Composable
private fun FloatingBottomBar(
    current: HomeDestination,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(999.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ),
            modifier = Modifier
                .wrapContentWidth()
                .height(56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                BottomBarItem(
                    icon = Icons.Rounded.Home,
                    label = "Tủ thuốc",
                    selected = current == HomeDestination.HOME,
                    onClick = onHomeClick
                )
                BottomBarItem(
                    icon = Icons.Rounded.History,
                    label = "Nhật ký",
                    selected = current == HomeDestination.HISTORY,
                    onClick = onHistoryClick
                )
                BottomBarItem(
                    icon = Icons.Rounded.Settings,
                    label = "Cài đặt",
                    selected = current == HomeDestination.SETTINGS,
                    onClick = onSettingsClick
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
```

---

### 3.7. Hook vào NavHost (gợi ý nhanh)

Trong `NavHost` chính của app, bạn có thể:

```kotlin
composable("home") {
    HomeScreen(
        currentDestination = HomeDestination.HOME,
        onGroupClick = { groupId -> navController.navigate("group/$groupId") },
        onAddMedicineClick = { navController.navigate("add_medicine") },
        onHistoryClick = { navController.navigate("history") },
        onSettingsClick = { navController.navigate("settings") }
    )
}
```

---

Như vậy:

* **HomeScreen** = tủ kính nhiều ngăn, mỗi ngăn là 1 nhóm thuốc có:

  * Tổng số thuốc
  * Số thuốc sắp hết hạn (≤ 30 ngày)
  * Số thuốc đã được dùng ít nhất 1 lần trong 7 ngày qua
* **History tab** + **badge “dùng gần đây”** ở GroupCabinet + **bottom bar** đều đã khớp logic event/log mà mình với bạn xây từ trước.

Nếu bạn muốn bước tiếp, mình có thể:

* Viết luôn `SettingsScreen` skeleton (các toggle kiểu: ẩn thuốc hết hàng, cảnh báo HSD, đơn vị mặc định, language vv.),
* Hoặc gộp toàn bộ spec/kiến trúc Tủ Thuốc thành 1 file Markdown “Tủ Thuốc v1 – Product & Tech Spec” để bạn dùng như tài liệu chính thức của app.

Ok, giờ mình gom lại “vũ trụ Tủ Thuốc” cho gọn và thông minh nha 😌

Mình chia làm 2 phần đúng yêu cầu:

1. **Sơ đồ luồng event** (add thuốc → log → history → badge)
2. **Review kiến trúc tổng thể Tủ Thuốc** + gợi ý dọn lại cho gọn, dễ maintain

---

## 1. Sơ đồ luồng event – từ hành động → log → history → badge

### 1.1. Bức tranh tổng thể (big picture)

```text
UI (Screens + BottomSheet)
        │
        ▼
ViewModel (AddMedicineVM, MedicineDetailVM, GroupCabinetVM, HistoryVM)
        │
        ▼
Domain services
    - MedicineRepository
    - HistoryRepository
    - MedicineUsageLogger   ← CHỖ DUY NHẤT ghi UsageLog + chỉnh inventory
        │
        ▼
Data layer (Room)
    - DAOs: MedicineDao, InventoryDao, UsageLogDao, MemberDao...
        │
        ▼
Flows từ DB
    - InventoryDao.getInventoryForGroup(...)
    - UsageLogDao.getDailyUsageSince(...)
    - UsageLogDao.getMedicineRecentUsageSince(...)
        │
        ▼
ViewModel (GroupCabinetVM, HistoryVM, HomeVM)
        │
        ▼
UI:
    - HistoryScreen (chart, top thuốc, top member, expiry...)
    - GroupCabinetScreen (badge "dùng gần đây")
    - HomeScreen (nhóm nào dùng nhiều gần đây)
```

---

### 1.2. Flow 1 – Thêm thuốc mới (AddMedicine)

**Event:** user thêm thuốc vào tủ.

```text
AddMedicineScreen
    └─(bấm "Lưu vào tủ")→ AddMedicineViewModel.save()
        1. Tạo MedicineEntity → MedicineRepository.upsertMedicine()
        2. Tạo InventoryItemEntity → MedicineRepository.upsertInventory()
        3. Gọi MedicineUsageLogger.logStockAdded(...)
                └→ UsageLogDao.insert(UsageActionType.STOCK_ADDED)

DB được cập nhật:
    - medicines
    - inventory_items
    - usage_logs

Các màn hình hưởng lợi:
    - GroupCabinetViewModel:
        * đọc InventoryDao.getInventoryForGroup(groupId)
        * list thuốc mới xuất hiện ngay
    - HistoryViewModel:
        * HistoryRepository.getOverview() → tổng số event tăng
        * RecentActivitiesCard thêm dòng "Thêm X vào tủ (+16 viên)"
        * nếu có logic riêng cho STOCK_ADDED thì top chart / timeline cũng phản ánh
```

---

### 1.3. Flow 2 – Ghi nhận “ĐÃ DÙNG” (Dose taken) từ bottom sheet

**Event:** trong `MedicineDetailScreen` bấm “Ghi nhận đã dùng”.

```text
MedicineDetailScreen
    └─(bấm "Ghi nhận đã dùng")→ show bottom sheet
        └─(bấm "Lưu lại")→ MedicineDetailViewModel.confirmLogDose()
             └→ MedicineUsageLogger.logDoseTaken(
                     medicineId,
                     memberId,
                     inventoryId,
                     amount,
                     unit,
                     note
                 )
                 1. Nếu có inventoryId & amount:
                      - InventoryDao.getById()
                      - update quantity = quantity - amount
                 2. UsageLogDao.insert(UsageActionType.DOSE_TAKEN, ...)

DB cập nhật:
    - inventory_items: số lượng giảm
    - usage_logs: thêm 1 dòng DOSE_TAKEN

Phản ánh ra UI:

1) GroupCabinetViewModel
   - InventoryDao.getInventoryForGroup() → số lượng hiển thị giảm
   - UsageLogDao.getMedicineRecentUsageSince(7 ngày)
        → buildRecentUsageText(...) → "Dùng 3 lần · Hôm qua"
   - MedicineItemUi.recentlyUsed = true + recentUsageText ≠ null
   => Card thuốc có badge AssistChip: "Dùng 3 lần · Hôm qua"

2) HistoryViewModel
   - HistoryRepository.getOverview(): 
       totalDoses++, activeDays cập nhật nếu là ngày mới
   - getTopMedicines(): thuốc này nhảy lên top
   - getTopMembers(): thành viên đó nhảy lên top
   - getDailyUsage(): chart bar của ngày hôm đó tăng thêm 1
   - getRecentActivities(): thêm dòng "Bé Na đã dùng Paracetamol 500mg (2 viên)"
```

---

### 1.4. Flow 3 – Bỏ thuốc hết hạn (Expired discarded)

**Event:** trong History / danh sách “Thuốc sắp hết hạn”, user bấm icon “Đã bỏ”.

```text
UpcomingExpiriesCard
   └─(bấm icon delete)→ HistoryViewModel.onDiscardExpired(inventoryId)
        └→ MedicineUsageLogger.logExpiredDiscarded(inventoryId)
            1. InventoryDao.getById(inventoryId)
            2. update quantity = 0
            3. UsageLogDao.insert(UsageActionType.EXPIRED_DISCARDED, amount = quantity cũ)

DB:
    - inventory_items: thuốc đó còn 0 trong tủ
    - usage_logs: thêm event EXPIRED_DISCARDED

UI:

- GroupCabinetViewModel:
    * InventoryDao.getInventoryForGroup() → nếu quantity=0 bạn có thể:
        - ẩn thuốc (nếu chọn ẩn khi hết hàng)
        - hoặc hiển thị "0 viên"
- HistoryViewModel:
    * getUpcomingExpiries(): item biến mất khỏi danh sách “sắp hết hạn”
    * getRecentActivities(): thêm dòng "Đã bỏ thuốc hết hạn: Paracetamol 500mg (16 viên)"
```

---

### 1.5. Flow 4 – Chỉnh tồn kho thủ công (Stock corrected)

**Event:** user chỉnh số lượng trong màn chi tiết / màn tồn kho.

```text
UI chỉnh số lượng
    └→ ViewModel.onUpdateQuantity(inventoryId, newQuantity)
        1. InventoryDao.getById(inventoryId)
        2. tính delta = newQuantity - current.quantity
        3. MedicineUsageLogger.logStockCorrected(inventoryId, delta, note)

Logger:
    - update quantity = newQuantity
    - insert UsageLogEntity(UsageActionType.STOCK_CORRECTED, amount=delta)

History:
   - RecentActivitiesCard: "Điều chỉnh số lượng Paracetamol (Δ -4 viên)"
   - Overview: tuỳ bạn có tính STOCK_CORRECTED vào tổng quan không (thường là không, chỉ DOSE_TAKEN)
```

---

### 1.6. Flow 5 – Sửa thông tin thuốc (Info edited)

**Event:** user sửa tên/hàm lượng/ghi chú ở `MedicineDetailScreen`.

```text
UI form "Sửa thông tin thuốc"
   └→ ViewModel.onMedicineInfoSaved(medicine)
        1. MedicineRepository.upsertMedicine(medicine)
        2. MedicineUsageLogger.logInfoEdited(medicine.id, "Cập nhật thông tin thuốc")

History:
   - RecentActivitiesCard: "Vừa cập nhật thông tin cho Paracetamol 500mg"
   - Các nơi khác (GroupCabinet, History list, Dược thư) đã luôn hiển thị tên mới.
```

---

## 2. Review kiến trúc tổng thể Tủ Thuốc & đề xuất “dọn cho gọn”

Mình tổng kết kiến trúc hiện tại (theo những gì mình với bạn đã xây) + đề xuất chỉnh lại nhẹ cho **rõ lớp, ít trùng lặp, dễ mở rộng**.

### 2.1. Layering: đang đi đúng hướng ✅

Bạn đang có 3 lớp rất rõ:

1. **Data layer (Room)**

   * `AppDatabase`, `Converters`
   * Entities: `CabinetEntity`, `MemberEntity`, `MedicineGroupEntity`,
     `DrugMonographEntity`, `MedicineEntity`, `InventoryItemEntity`, `UsageLogEntity`
   * DAOs: `MedicineDao`, `InventoryDao`, `UsageLogDao`, `MemberDao`, `CabinetDao`, `MedicineGroupDao`, `DrugMonographDao`

2. **Domain / Repository layer**

   * `MedicineRepository` (quản lý thuốc + tồn kho cơ bản)
   * `HistoryRepository` (tổng hợp thống kê, daily usage, top thuốc, top member…)
   * `MedicineUsageLogger` (service domain cho logging + điều chỉnh tồn kho)

3. **UI layer (Compose + ViewModel)**

   * Home: `HomeScreen` + `HomeViewModel`
   * Group: `GroupCabinetScreen` + `GroupCabinetViewModel`
   * Detail: `MedicineDetailScreen` + `MedicineDetailViewModel`
   * Add flow: `AddMedicineScreen` + `AddMedicineViewModel`
   * Dược thư: `DrugReferenceScreen`, `DrugMonographDetailScreen`
   * History: `HistoryScreen` + `HistoryViewModel`

→ Về **hướng kiến trúc**, bạn đang rất ổn: MVVM + Repository + Room, domain service riêng cho logger.
Mình chỉ đề xuất **dọn & chuẩn hoá** vài điểm sau để sau này team/AI đỡ rối.

---

### 2.2. Đề xuất 1 – Chỉ cho ViewModel nói chuyện với *Repository / Domain service*, không nói chuyện trực tiếp với DAO

Hiện trong skeleton:

* `HistoryViewModel` dùng `HistoryRepository` ✅
* Một số ViewModel khác (ví dụ `MedicineDetailViewModel`) mình có dùng trực tiếp `medicineDao`, `inventoryDao`, `memberDao` (cho nhanh).

👉 Gợi ý **“clean” hơn**:

* Tạo thêm repositories nhỏ:

  * `CabinetRepository`
  * `MemberRepository`
  * (hoặc `HouseholdRepository` chứa Cabinet + Member luôn)
* Cho tất cả ViewModel chỉ inject:

  * `MedicineRepository`
  * `HistoryRepository`
  * `HouseholdRepository` (Cabinet + Member)
  * `MedicineUsageLogger`

Trong `MedicineDetailViewModel.loadMedicine()`:

* Thay vì gọi thẳng DAO:

  * gọi `medicineRepository.getMedicineWithInventory(medicineId)` (suspend hoặc Flow)
  * gọi `householdRepository.getMembers()`

=> Ưu điểm:

* Dễ thay đổi logic truy vấn mà không chạm ViewModel
* Bạn muốn thêm cache, thêm xử lý fallback cũng ở repository.

---

### 2.3. Đề xuất 2 – Dùng “mapper” rõ ràng giữa DAO Row ↔ UI model

Hiện có nhiều model “Row” / “Ui”:

* `MedicineWithInventory` (projection từ SQL)
* `MedicineItemUi` (cho GroupCabinet)
* `InventoryOptionUi` (cho bottom sheet “Đã dùng”)
* `UpcomingExpiry`, `HistoryActivity`, `TopMedicineUsage`…

👉 Để đỡ **copy-paste code mapping** lung tung trong ViewModel, bạn có thể:

* Tạo gói `mapper/` hoặc file extension:

```kotlin
fun MedicineWithInventory.toGroupItem(
    recentUsage: MedicineRecentUsage?
): MedicineItemUi { ... }

fun ExpiringItemRow.toUpcomingExpiry(): UpcomingExpiry { ... }

fun DailyUsageRow.toUsagePerDay(): UsagePerDay { ... }
```

* Tất cả mapping này để ở **data layer/domain layer**, không để ở UI.
* ViewModel chỉ cần gọi mấy hàm map này, không tự xử lý `ChronoUnit`, `format...`, `coerceAtLeast` tùm lum.

---

### 2.4. Đề xuất 3 – `MedicineUsageLogger` là “domain service” chính thức

Hiện nó đã:

* Trừ tồn kho
* Ghi usage log
* Bọc trong `db.withTransaction { ... }`

Mình recommend:

* Cho **mọi logic thay đổi tồn kho + usage log** đều đi qua đây:

  * AddMedicineFlow: đã dùng `logStockAdded` ✅
  * Ghi nhận đã dùng: `logDoseTaken` ✅
  * Bỏ thuốc hết hạn: `logExpiredDiscarded` ✅
  * Chỉnh tồn kho: `logStockCorrected` ✅
  * Sửa info thuốc: `logInfoEdited` ✅

Không cho bất kì ViewModel nào:

* tự gọi `inventoryDao.update()` + `usageLogDao.insert()` song song.
  → Tránh vụ lệch data (quên log, hoặc log nhưng quên update tồn kho).

Bạn đang làm đúng hướng; chỉ cần **kỷ luật**:

> “mutation” nào đụng tới inventory + usage → bắt buộc đi qua `MedicineUsageLogger`.

---

### 2.5. Đề xuất 4 – Chuẩn hoá Date/Time

Hiện trạng:

* DB dùng `String` + `TypeConverter` ↔ `LocalDate` / `LocalDateTime`.
* Một số chỗ để `at: String` trong Row, rồi `LocalDateTime.parse`.
* Format hiển thị dùng nhiều `DateTimeFormatter` khác nhau.

Gợi ý:

1. **Trong Entity:**

   * `expiryDate: LocalDate?` ✅
   * `at: LocalDateTime` ✅ (UsageLogEntity)

2. **Trong Row (DAO projections):**

   * Để dạng `String` là ok (SQL `DATE(at)`…), chuyển tại Repository/Mapper.

3. **Chuẩn hóa Formatter:**

   * Tạo file `DateFormats.kt`:

     ```kotlin
     object DateFormats {
         val dayMonth = DateTimeFormatter.ofPattern("dd/MM")
         val dateTimeShort = DateTimeFormatter.ofPattern("HH:mm dd/MM")
         val isoDate: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
         val isoDateTime: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
     }
     ```

   * Tất cả `format()`/`parse()` dùng chung từ đây.

   * Nếu sau này muốn đổi format theo locale (VN/EN), chỉ cần sửa 1 chỗ.

---

### 2.6. Đề xuất 5 – Package structure rõ theo “feature”

Thay vì chia theo “layer” hoàn toàn (ui/, data/, domain/), bạn có thể áp dụng kiểu **Hybrid**:

```text
com.tuthuoc.app
 ├─ data
 │   ├─ local
 │   │   ├─ AppDatabase.kt
 │   │   ├─ entity/
 │   │   └─ dao/
 │   └─ repository/
 ├─ domain
 │   ├─ model/      (HistoryOverview, UpcomingExpiry,... nếu muốn tách khỏi data)
 │   └─ service/
 │       └─ MedicineUsageLogger.kt
 └─ feature
     ├─ home/
     │   ├─ HomeScreen.kt
     │   ├─ HomeViewModel.kt
     │   └─ HomeModels.kt
     ├─ group/
     │   ├─ GroupCabinetScreen.kt
     │   ├─ GroupCabinetViewModel.kt
     │   └─ GroupModels.kt
     ├─ medicine_detail/
     ├─ add_medicine/
     ├─ drug_reference/
     └─ history/
         ├─ HistoryScreen.kt
         ├─ HistoryViewModel.kt
         └─ HistoryModels.kt
```

Ưu điểm:

* Mỗi feature (history, group, detail) tự “gói” UI + ViewModel + model UI của nó.
* Data/domain vẫn là “core” dùng chung ở trên.

---

### 2.7. Đề xuất 6 – Index & performance

Vì bạn có thể có khá nhiều log / thuốc:

* Với `usage_logs`, nên chắc chắn có index:

```kotlin
@Entity(
    tableName = "usage_logs",
    indices = [
        Index("medicineId"),
        Index("memberId"),
        Index("at"),
        Index("actionType")
    ]
)
data class UsageLogEntity( ... )
```

* Với `inventory_items`, index `medicineId`, `cabinetId`, `expiryDate` như đã có là hợp lý.

→ Đảm bảo query History & “Thuốc sắp hết hạn” nhanh, không lag UI.

---

### 2.8. Đề xuất 7 – Một chút về UX copywriting

Bạn đang đi đúng vibe:

* History = “Nhật ký tủ thuốc” (rất nice)
* Các đoạn:

  * “Mỗi lần ghi nhận giúp bạn nhớ lại hành trình chăm sóc sức khoẻ của cả nhà.”
  * “Thuốc được dùng nhiều nhất”, “Ai dùng thuốc nhiều nhất”, “Thuốc sắp hết hạn”…

Khi lên production, có thể thêm **1–2 câu nhắc nhẹ** để user hiểu:

* “Ứng dụng không thay thế tư vấn y khoa. Luôn hỏi ý kiến bác sĩ khi cần.”
* “Thông tin về liều dùng, an toàn chỉ mang tính tham khảo.”

Chỉ cần 1 đoạn nhỏ ở màn Dược thư + History là đủ.

---

Nếu bạn muốn bước tiếp nữa, mình có thể:

* Viết luôn **HomeScreen hoàn chỉnh** (dựa trên tủ kính + group card + badge “X thuốc đã dùng 7 ngày qua”) theo đúng style glass bạn thích,
* Hoặc gom toàn bộ thành **1 tài liệu “Spec Tủ Thuốc v1”** (markdown) để bạn quản lý như spec dự án.



