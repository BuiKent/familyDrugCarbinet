//
//  OnboardingView.swift
//  FamilyDrugCabinet
//
//  Onboarding flow for new users.
//  Based on Android OnboardingScreen.kt
//

import SwiftUI

struct OnboardingView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = OnboardingViewModel()
    var onComplete: () -> Void
    
    var body: some View {
        ZStack {
            // Background
            themeManager.backgroundGradient
                .ignoresSafeArea()
            
            VStack(spacing: 0) {
                // Page Content
                TabView(selection: $viewModel.currentPage) {
                    ForEach(0..<viewModel.pages.count, id: \.self) { index in
                        OnboardingPageView(page: viewModel.pages[index])
                            .tag(index)
                    }
                }
                .tabViewStyle(PageTabViewStyle(indexDisplayMode: .never))
                
                // Bottom Section
                VStack(spacing: 24) {
                    // Page Indicator
                    HStack(spacing: 8) {
                        ForEach(0..<viewModel.pages.count, id: \.self) { index in
                            Circle()
                                .fill(index == viewModel.currentPage ? themeManager.primaryColor : themeManager.textSecondaryColor.opacity(0.3))
                                .frame(width: index == viewModel.currentPage ? 12 : 8, height: index == viewModel.currentPage ? 12 : 8)
                                .animation(.easeInOut(duration: 0.2), value: viewModel.currentPage)
                        }
                    }
                    
                    // Navigation Buttons
                    HStack(spacing: 16) {
                        if viewModel.currentPage > 0 {
                            Button(action: { viewModel.previousPage() }) {
                                Text("Quay lại")
                                    .font(.headline)
                                    .foregroundColor(themeManager.textPrimaryColor)
                                    .frame(maxWidth: .infinity)
                                    .padding()
                                    .background(
                                        RoundedRectangle(cornerRadius: 12)
                                            .stroke(themeManager.textSecondaryColor.opacity(0.3), lineWidth: 1)
                                    )
                            }
                        }
                        
                        Button(action: {
                            if viewModel.isLastPage {
                                viewModel.completeOnboarding()
                                onComplete()
                            } else {
                                viewModel.nextPage()
                            }
                        }) {
                            Text(viewModel.isLastPage ? "Bắt đầu" : "Tiếp tục")
                                .font(.headline)
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding()
                                .background(themeManager.primaryColor)
                                .cornerRadius(12)
                        }
                    }
                    
                    // Skip Button
                    if !viewModel.isLastPage {
                        Button(action: {
                            viewModel.completeOnboarding()
                            onComplete()
                        }) {
                            Text("Bỏ qua")
                                .font(.subheadline)
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    }
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 40)
            }
        }
    }
}

// MARK: - Onboarding Page View
struct OnboardingPageView: View {
    let page: OnboardingPage
    @EnvironmentObject var themeManager: ThemeManager
    
    var body: some View {
        VStack(spacing: 40) {
            Spacer()
            
            // Icon
            Image(systemName: page.icon)
                .font(.system(size: 80))
                .foregroundColor(themeManager.primaryColor)
            
            // Title
            Text(page.title)
                .font(.title)
                .fontWeight(.bold)
                .foregroundColor(themeManager.textPrimaryColor)
                .multilineTextAlignment(.center)
            
            // Description
            Text(page.description)
                .font(.body)
                .foregroundColor(themeManager.textSecondaryColor)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 32)
            
            Spacer()
            Spacer()
        }
        .padding()
    }
}

// MARK: - View Model
class OnboardingViewModel: ObservableObject {
    @Published var currentPage = 0
    
    let pages: [OnboardingPage] = [
        OnboardingPage(
            icon: "cross.case.fill",
            title: "Tủ thuốc gia đình",
            description: "Quản lý thuốc và sức khỏe của cả gia đình một cách thông minh và tiện lợi."
        ),
        OnboardingPage(
            icon: "barcode.viewfinder",
            title: "Quét mã để thêm thuốc",
            description: "Chỉ cần quét mã vạch hoặc chụp ảnh đơn thuốc để thêm thuốc nhanh chóng."
        ),
        OnboardingPage(
            icon: "bell.badge.fill",
            title: "Nhắc nhở uống thuốc",
            description: "Đặt lịch nhắc nhở để không bao giờ quên uống thuốc đúng giờ."
        ),
        OnboardingPage(
            icon: "exclamationmark.triangle.fill",
            title: "Cảnh báo an toàn",
            description: "Nhận cảnh báo về tương tác thuốc, dị ứng và thuốc hết hạn."
        ),
        OnboardingPage(
            icon: "person.3.fill",
            title: "Cho cả gia đình",
            description: "Quản lý thuốc cho nhiều thành viên với hồ sơ sức khỏe riêng biệt."
        )
    ]
    
    var isLastPage: Bool {
        currentPage == pages.count - 1
    }
    
    func nextPage() {
        guard currentPage < pages.count - 1 else { return }
        withAnimation {
            currentPage += 1
        }
    }
    
    func previousPage() {
        guard currentPage > 0 else { return }
        withAnimation {
            currentPage -= 1
        }
    }
    
    func completeOnboarding() {
        UserDefaults.standard.set(true, forKey: "hasCompletedOnboarding")
    }
}

// MARK: - Model
struct OnboardingPage: Identifiable {
    let id = UUID()
    let icon: String
    let title: String
    let description: String
}

#Preview {
    OnboardingView(onComplete: {})
        .environmentObject(ThemeManager())
}
