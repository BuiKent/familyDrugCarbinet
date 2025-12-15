import SwiftUI
#if os(iOS)
import AVFoundation
#endif

struct ScanView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var navigationRouter: NavigationRouter
    @StateObject private var viewModel = ScanViewModel()
    @State private var showImagePicker = false
    @State private var selectedImage: UIImage?
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                VStack(spacing: 24) {
                    headerSection
                    cameraSection
                    controlsSection
                    privacyNotice
                }
                .padding()
                
                if viewModel.isProcessing {
                    Color.black.opacity(0.5)
                        .ignoresSafeArea()
                    LoadingView(message: "Đang xử lý...")
                }
            }
            .navigationTitle(L10n.Scan.title)
            .sheet(isPresented: $showImagePicker) {
                ImagePicker(image: $selectedImage)
            }
            .onChange(of: selectedImage) { _, newImage in
                if let image = newImage {
                    viewModel.processImage(image)
                }
            }
        }
    }
    
    // MARK: - Header
    private var headerSection: some View {
        VStack(spacing: 8) {
            Image(systemName: "doc.text.viewfinder")
                .font(.system(size: 48))
                .foregroundColor(themeManager.primaryColor)
            
            Text(L10n.Scan.title)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            Text(L10n.Scan.subtitle)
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
                        .overlay(
                            // Scan frame
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(themeManager.primaryColor, lineWidth: 2)
                                .padding(40)
                        )
                } else {
                    // Permission request
                    VStack(spacing: 16) {
                        Image(systemName: "camera.badge.ellipsis")
                            .font(.system(size: 48))
                            .foregroundColor(themeManager.textSecondaryColor)
                        
                        Text(L10n.Scan.cameraPermission)
                            .font(themeManager.headlineFont())
                            .foregroundColor(themeManager.textPrimaryColor)
                        
                        Text(L10n.Scan.cameraPermissionDesc)
                            .font(themeManager.captionFont())
                            .foregroundColor(themeManager.textSecondaryColor)
                            .multilineTextAlignment(.center)
                        
                        Button(L10n.Scan.grantPermission) {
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
                    Text(L10n.Scan.gallery)
                        .font(themeManager.captionFont())
                }
                .foregroundColor(themeManager.textPrimaryColor)
            }
            .buttonStyle(.plain)
            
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
            .buttonStyle(.plain)
            .disabled(!viewModel.cameraPermissionGranted)
            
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
            .buttonStyle(.plain)
        }
    }
    
    // MARK: - Privacy Notice
    private var privacyNotice: some View {
        HStack(spacing: 8) {
            Image(systemName: "lock.shield")
                .foregroundColor(themeManager.textSecondaryColor)
            
            Text(L10n.Scan.privacy)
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
        case .off: return L10n.Scan.flashOff
        case .on: return L10n.Scan.flashOn
        case .auto: return L10n.Scan.flashAuto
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
        picker.sourceType = .photoLibrary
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
