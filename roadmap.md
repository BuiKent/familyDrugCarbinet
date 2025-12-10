# FamilyDrugCabinet - Feature Roadmap

## Phân tích từ demo.md - Kế hoạch vs Thực tế

---

## ✅ Core Features - ĐÃ TRIỂN KHAI

| Feature | Status | Screen/Component |
|---------|--------|------------------|
| Tủ thuốc theo nhóm (card view) | ✅ | HomeScreen |
| Chi tiết thuốc | ✅ | MedicineDetailScreen |
| GroupCabinetScreen | ✅ | GroupCabinetScreen |
| Thêm thuốc mới | ✅ | AddMedicineScreen |
| Chỉnh sửa thuốc | ✅ | EditMedicineScreen |
| Dược thư + chi tiết | ✅ | DrugReferenceScreen, DrugMonographDetailScreen |
| Lịch dùng thuốc | ✅ | ScheduleScreen, AddScheduleScreen |
| Lịch sử dùng thuốc | ✅ | HistoryScreen |
| Emergency Kits | ✅ | EmergencyKitsScreen |
| Cabinet Scan (OCR) | ✅ | CabinetScanScreen, ScannerScreen |
| Onboarding | ✅ | OnboardingScreen |
| Settings + Members | ✅ | SettingsScreen |
| Search Dialog | ✅ | SearchDialog |
| Add Stock Dialog | ✅ | AddStockDialog |
| Active Ingredient Join | ✅ | DAO queries |
| AboutScreen | ✅ | AboutScreen |
| PremiumScreen Navigation | ✅ | PremiumScreen |

---

## 🔧 Priority Features cho Release ✅

### 1. Multi-Cabinet Selector trên HomeScreen ✅
- [x] Thêm chip row để chọn tủ (Nhà chính, Túi du lịch, etc.)
- [x] Filter medicines theo cabinet đã chọn
- [x] Nhớ lựa chọn cabinet trong DataStore

### 2. Notification thực cho hạn dùng ✅
- [x] Implement WorkManager để check hạn dùng hàng ngày
- [x] Gửi notification khi thuốc sắp hết hạn (30 ngày)
- [x] Respect user settings cho notification preferences

### 3. Cảnh báo trùng hoạt chất ✅
- [x] Khi thêm thuốc mới, check xem có thuốc cùng monographId không
- [x] Hiển thị warning dialog nếu có trùng
- [x] Cho phép user xác nhận để tiếp tục

### 4. Filter Chips nâng cao trên HomeScreen ✅
- [x] Thêm filter: "Sắp hết hạn", "OTC", "Kê đơn"
- [x] Persist filter state

---

## ✅ Core Features - ĐÃ HOÀN THIỆN

| Feature | Trạng thái | Gợi ý |
|---------|-----------|-------|
| Member profile đầy đủ | ✅ Hoàn thành | MemberManagementScreen |
| Notification lịch uống | ✅ Hoàn thành | AlarmManager integration |

---

## ✅ Smart Features - ĐÃ HOÀN THIỆN (Mới)

| Feature | Mô tả | Trạng thái |
|---------|-------|-----------|
| Health Twin | Gợi ý thuốc thiếu dựa trên hồ sơ gia đình | ✅ Hoàn thành |
| Rule-based Safety Check | Kiểm tra liều an toàn real-time | ✅ Hoàn thành |
| Cảnh báo tương tác thuốc | Kiểm tra thuốc A + B conflict | ✅ Hoàn thành (30+ tương tác) |
| Hồ sơ dị ứng/bệnh nền | Cảnh báo trong chi tiết thuốc | ✅ Hoàn thành |

### Chi tiết Health Twin:
- Phân tích thành viên gia đình (tuổi, bệnh nền, dị ứng)
- So sánh với inventory hiện tại
- Đề xuất thuốc cần mua theo priority (HIGH/MEDIUM/LOW)
- Điểm sức khỏe tủ thuốc (0-100)

### Chi tiết Safety Check:
- Kiểm tra liều đơn tối đa (mg/lần)
- Kiểm tra tổng liều 24h (mg/ngày)
- Kiểm tra khoảng cách tối thiểu giữa các lần
- Tính liều theo cân nặng cho trẻ em (mg/kg)
- Giảm liều cho người cao tuổi

---

## 🔶 Advanced Features (v1.5-v2)

| Feature | Mô tả | Trạng thái |
|---------|-------|-----------|
| Log sức khỏe + timeline | Thêm notes rich cho UsageLog | ✅ Hoàn thành |

---

## 🚀 Viễn tưởng (R&D - Future)

| Feature | Mô tả |
|---------|-------|
| AI scan toàn bộ tủ thuốc | Camera quét cả tủ, AI nhận dạng hộp thuốc |
| AR overlay | Camera hướng vào tủ, hiển thị label AR cho từng hộp |
| OCR đơn thuốc | Scan toa thuốc PDF/JPG → tự tạo schedule |

---

## Progress Tracking

### Phase 1 - Release Ready ✅
- [x] Multi-Cabinet selector
- [x] Expiry notifications
- [x] Duplicate active ingredient warning
- [x] Filter chips

### Phase 2 - Post Release ✅
- [x] Member profile editing
- [x] Schedule notifications with AlarmManager
- [x] Allergy/condition warnings
- [x] Persist cabinet/filter selection

### Phase 3 - Advanced ✅
- [x] Notification preferences respect
- [x] Health timeline with rich notes
- [x] Drug interaction database

### Phase 4 - Smart Features ✅ (Mới)
- [x] Health Twin Screen
- [x] Dose Safety Checker
- [x] Real-time safety warnings in TakeDoseDialog
- [x] Member selection in dose logging
