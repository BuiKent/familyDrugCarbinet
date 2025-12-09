# Ads implementation review (bugs/risks/perf) – no code changes yet

## App Open
- Frequency cap dễ bị vô hiệu: `lastAdShownTime` bị reset về 0 trong `preloadAd()` và không persist, nên mỗi launch mới có thể bỏ qua cap 15 phút. Cần lưu/persist hoặc đừng reset khi preload.
- `managerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)` không bị cancel ở đâu → nguy cơ leak/retry tiếp sau khi Activity đóng.
- `showDelaySeconds` khai báo nhưng không dùng; nếu muốn delay 3s thì cần áp dụng, nếu không nên bỏ.
- Không thấy kiểm tra premium/consent trước khi load/show → nguy cơ hiển thị cho user đã trả phí hoặc chưa consent.

## Interstitial
- Tương tự app-open: `lastAdShownTime` reset về 0 trong `preloadAd()` và không persist qua process → cap 15 phút có thể bị bỏ qua khi app restart.
- `managerScope`/retry không gắn lifecycle → có thể load/show sau khi màn hình đóng nếu gọi muộn.
- Không gate premium/consent ở cấp manager (phụ thuộc caller); dễ quên check khi gọi mới.
- Clear cache trước khi show (`interstitialAds[placement] = null`) rồi reload trong callback; nếu show() fail sớm có thể mất ad và không reload ngay.

## Banner
- Retry coroutine scope (`retryScope = remember { CoroutineScope(Dispatchers.Main) }`) không cancel onDispose → có thể còn chạy sau khi composable bị dispose.
- AdListener gắn vào AdView nhưng không remove; destroy trong onDispose nhưng không catch coroutine jobs.
- Premium check phụ thuộc `settingsStore` truyền vào; nếu null thì luôn load ads (gọi sai có thể hiển thị cho premium).

## Native
- `NativeAdManager` giữ `_currentNativeAd` và chỉ destroy khi `destroy()` được gọi; nếu host không gọi đúng lifecycle → leak.
- Không gate premium/consent trong manager; phụ thuộc composable `NativeAdCard` (nhưng manager có thể được gọi từ nơi khác).
- No-fill / retry logic tối giản, không backoff hay cap; có thể spam load nếu được gọi liên tục.

## Chung / Consent / Release readiness
- Consent: chỉ thấy `MainActivity` gọi `ConsentManager.requestConsentInfoUpdate`; chưa thấy block load/show khi chưa consent (cần check đường gọi thực tế).
- Ad unit IDs lấy từ BuildConfig; cần đảm bảo debug/test IDs đúng và không bị trộn khi release.
- Không log/telemetry unified: khó theo dõi tỉ lệ fail show/load theo placement để tối ưu.
- Lifecycle: các scope riêng lẻ không cancel → tiềm ẩn leak/hoạt động ngoài vòng đời nếu Activity/ViewModel bị hủy.
- Frequency caps không persist → sau cold start có thể hiển thị dày hơn mong muốn.
