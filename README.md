# Tủ thuốc gia đình / Family Drug Cabinet

> **Dự án đã dừng phát triển và được lưu trữ.** App liên quan tới y tế nên không phát hành trên Google Play. Mã nguồn được công khai để ai cần thì tham khảo hoặc phát triển tiếp.
>
> **This project is archived and no longer developed.** As a health-related app it is not published on Google Play. The source is public for anyone who wants to learn from it or continue it.

App Android quản lý thuốc trong nhà: có thuốc gì, để ở đâu, sắp hết hạn chưa, hôm nay ai uống thuốc gì.

An Android app that keeps track of the medicines at home: what you have, what is about to expire, and who takes what today.

## Tính năng / Features

- Tủ thuốc theo nhóm / Medicines organised by group
- Lịch uống thuốc có nhắc giờ / Dose schedule with system reminders
- Kiểm tra hạn dùng trong nền / Background expiry checks
- Quét đơn thuốc và mã vạch bằng ML Kit / Prescription OCR and barcode scanning with ML Kit
- Hồ sơ từng thành viên gia đình / Family member profiles
- Túi thuốc khẩn cấp / Emergency kits
- Sao lưu, khôi phục bằng tệp JSON / JSON backup and restore
- Dữ liệu lưu trên máy / Data is stored on the device

## Lưu ý y tế / Medical notice

App chỉ giúp ghi chép, không chẩn đoán, không kê đơn và không thay lời khuyên của bác sĩ, dược sĩ. Kết quả quét đơn thuốc có thể sai: luôn đối chiếu với đơn gốc.

This app is a record-keeping aid. It does not diagnose, prescribe or replace advice from a doctor or pharmacist. Scanned prescriptions can contain errors: always check them against the original.

## Build

JDK 21, Android Studio, Android 7.0+ (minSdk 24, targetSdk 36).

```bash
./gradlew :app:assembleDebug
```

Kotlin, Jetpack Compose, Room, WorkManager, CameraX, ML Kit. Mã nguồn còn phần quảng cáo và mua Premium từ lúc dự định lên Google Play; hãy thay ID AdMob bằng ID của bạn nếu dùng lại.
The code still contains the ads and Premium parts from the planned Google Play release; replace the AdMob IDs with your own if you reuse it.

Bản Flutter đang làm dở / Unfinished Flutter version: [FamilyDrugCarbinet-Flutter](https://github.com/BuiKent/FamilyDrugCarbinet-Flutter).

## Ủng hộ / Support

App miễn phí. Nếu thấy có ích, bạn có thể mời tác giả một ly cà phê: quét mã VietQR bằng app ngân hàng, hoặc gửi qua PayPal.

App is free. If you find it useful, you can buy the author a coffee by VietQR (Vietnamese banking apps) or PayPal.

- PayPal: [drson.hmu@gmail.com](https://www.paypal.com/donate/?business=drson.hmu%40gmail.com&no_recurring=0&currency_code=USD)
- Vietcombank: 1055988074

<img src="docs/donate/vietqr.png" alt="VietQR" width="280">

## Giấy phép / License

[MIT](LICENSE)
