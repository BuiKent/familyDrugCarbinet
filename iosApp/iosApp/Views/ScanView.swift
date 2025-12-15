import SwiftUI
import AVFoundation

struct ScanView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = ScanViewModel()
    @State private var showImagePicker = false
    @State private var selectedImage: UIImage?
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                VStack(spacing: 24) {
                    // Header
                    headerSection
                    
                    // Camera Preview or Placeholder
                    cameraSection
                    
                    // Controls
                    controlsSection
                    
                    // Privacy Notice
                    privacyNotice
                }
                .padding()
            }
            .navigationTitle("Quét đơn thuốc")
            .sheet(isPresented: $showImagePicker) {
                ImagePicker(image: $selectedImage)
            }
        }
    }
    
    // MARK: - Header
    private var headerSection: some View {
        VStack(spacing: 8) {
            Image(systemName: "doc.text.viewfinder")
                .font(.system(size: 48))
                .foregroundColor(themeManager.primaryColor)
            
            Text("Quét đơn thuốc")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            Text("Chụp ảnh đơn thuốc để tự động thêm vào tủ")
                .font(themeManager.captionFont())
                .foregroundColor(themeManager.textSecondaryColor)
                .multilineTextAlignment(.center)
        }
    }
    
    // MARK: - Camera Section
    private var cameraSection: some View {
        GlassCard {
            ZStack {
                if viewModel.cameraPermissionGranted {
                    // Camera preview placeholder
                    RoundedRectangle(cornerRadius: 16)
                        .fill(Color.black)
                        .aspectRatio(3/4, contentMode: .fit)
                        .overlay(
                            VStack(spacing: 12) {
                                Image(systemName: "camera.fill")
                                    .font(.largeTitle)
                                    .foregroundColor(.white.opacity(0.5))
                                Text("Camera Preview")
                                    .foregroundColor(.white.opacity(0.5))
                            }
                        )
                } else {
                    // Permission request
                    VStack(spacing: 16) {
                        Image(systemName: "camera.badge.ellipsis")
                            .font(.system(size: 48))
                            .foregroundColor(themeManager.textSecondaryColor)
                        
                        Text("Cần quyền truy cập camera")
                            .font(themeManager.headlineFont())
                            .foregroundColor(themeManager.textPrimaryColor)
                        
                        Text("Ứng dụng cần quyền camera để quét đơn thuốc")
                            .font(themeManager.captionFont())
                            .foregroundColor(themeManager.textSecondaryColor)
                            .multilineTextAlignment(.center)
                        
                        Button("Cấp quyền") {
                            viewModel.requestCameraPermission()
                        }
                        .buttonStyle(PrimaryButtonStyle())
                    }
                    .padding(32)
                }
            }
        }
    }
    
    // MARK: - Controls
    private var controlsSection: some View {
        HStack(spacing: 24) {
            // Gallery button
            Button(action: { showImagePicker = true }) {
                VStack(spacing: 8) {
                    Image(systemName: "photo.on.rectangle")
                        .font(.title2)
                    Text("Thư viện")
                        .font(themeManager.captionFont())
                }
                .foregroundColor(themeManager.textPrimaryColor)
            }
            
            // Capture button
            Button(action: { viewModel.capturePhoto() }) {
                ZStack {
                    Circle()
                        .fill(themeManager.primaryColor)
                        .frame(width: 72, height: 72)
                    
                    Circle()
                        .stroke(Color.white, lineWidth: 3)
                        .frame(width: 64, height: 64)
                }
            }
            
            // Flash button
            Button(action: { viewModel.toggleFlash() }) {
                VStack(spacing: 8) {
                    Image(systemName: viewModel.flashMode.icon)
                        .font(.title2)
                    Text(viewModel.flashMode.label)
                        .font(themeManager.captionFont())
                }
                .foregroundColor(themeManager.textPrimaryColor)
            }
        }
    }
    
    // MARK: - Privacy Notice
    private var privacyNotice: some View {
        HStack(spacing: 8) {
            Image(systemName: "lock.shield")
                .foregroundColor(themeManager.textSecondaryColor)
            
            Text("Dữ liệu đơn thuốc chỉ lưu trên thiết bị của bạn")
                .font(.caption)
                .foregroundColor(themeManager.textSecondaryColor)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(
            RoundedRectangle(cornerRadius: 8)
                .fill(themeManager.surfaceColor.opacity(0.5))
        )
    }
}

// MARK: - Flash Mode
enum FlashMode {
    case off, on, auto
    
    var icon: String {
        switch self {
        case .off: return "bolt.slash"
        case .on: return "bolt.fill"
        case .auto: return "bolt.badge.a"
        }
    }
    
    var label: String {
        switch self {
        case .off: return "Tắt"
        case .on: return "Bật"
        case .auto: return "Tự động"
        }
    }
}

// MARK: - Image Picker
struct ImagePicker: UIViewControllerRepresentable {
    @Environment(\.dismiss) var dismiss
    @Binding var image: UIImage?
    
    func makeUIViewController(context: Context) -> UIImagePickerController {
        let picker = UIImagePickerController()
        picker.delegate = context.coordinator
        return picker
    }
    
    func updateUIViewController(_ uiViewController: UIImagePickerController, context: Context) {}
    
    func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }
    
    class Coordinator: NSObject, UIImagePickerControllerDelegate, UINavigationControllerDelegate {
        let parent: ImagePicker
        
        init(_ parent: ImagePicker) {
            self.parent = parent
        }
        
        func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey : Any]) {
            if let image = info[.originalImage] as? UIImage {
                parent.image = image
            }
            parent.dismiss()
        }
        
        func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
            parent.dismiss()
        }
    }
}

#Preview {
    ScanView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
