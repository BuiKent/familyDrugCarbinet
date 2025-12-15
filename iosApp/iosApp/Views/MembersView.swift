import SwiftUI

struct MembersView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @Environment(\.dismiss) var dismiss
    @StateObject private var viewModel = MembersViewModel()
    @State private var showAddMember = false
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 16) {
                        if viewModel.members.isEmpty {
                            EmptyStateView(
                                icon: "person.3",
                                title: "Chưa có thành viên",
                                message: "Thêm thành viên gia đình để quản lý thuốc"
                            )
                        } else {
                            ForEach(viewModel.members, id: \.id) { member in
                                MemberCard(member: member)
                            }
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle("Thành viên")
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Đóng") { dismiss() }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { showAddMember = true }) {
                        Image(systemName: "plus.circle.fill")
                            .font(.title2)
                            .foregroundColor(themeManager.primaryColor)
                    }
                }
            }
            .sheet(isPresented: $showAddMember) {
                AddMemberView()
            }
        }
    }
}

// MARK: - Member Card
struct MemberCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let member: FamilyMember
    
    var body: some View {
        GlassCard {
            HStack(spacing: 16) {
                // Avatar
                ZStack {
                    Circle()
                        .fill(themeManager.primaryColor.opacity(0.2))
                        .frame(width: 56, height: 56)
                    
                    Text(member.emoji)
                        .font(.title)
                }
                
                // Info
                VStack(alignment: .leading, spacing: 4) {
                    Text(member.name)
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    HStack(spacing: 8) {
                        if let age = member.age {
                            Text("\(age) tuổi")
                        }
                        
                        if member.isPregnant {
                            Text("🤰 Mang thai")
                        }
                        
                        if member.isBreastfeeding {
                            Text("🤱 Cho con bú")
                        }
                    }
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
                    
                    if !member.allergies.isEmpty {
                        HStack(spacing: 4) {
                            Image(systemName: "exclamationmark.triangle.fill")
                                .foregroundColor(.orange)
                            Text("Dị ứng: \(member.allergies)")
                        }
                        .font(.caption)
                        .foregroundColor(.orange)
                    }
                }
                
                Spacer()
                
                // Edit button
                Button(action: {}) {
                    Image(systemName: "pencil.circle")
                        .font(.title2)
                        .foregroundColor(themeManager.textSecondaryColor)
                }
            }
            .padding(16)
        }
    }
}

// MARK: - Add Member View
struct AddMemberView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @Environment(\.dismiss) var dismiss
    @State private var name = ""
    @State private var birthYear = ""
    @State private var weight = ""
    @State private var allergies = ""
    @State private var conditions = ""
    @State private var isPregnant = false
    @State private var isBreastfeeding = false
    @State private var selectedEmoji = "👤"
    
    let emojis = ["👤", "👶", "👦", "👧", "👨", "👩", "👴", "👵", "🧑"]
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 20) {
                        // Emoji selector
                        VStack(spacing: 12) {
                            Text(selectedEmoji)
                                .font(.system(size: 60))
                            
                            ScrollView(.horizontal, showsIndicators: false) {
                                HStack(spacing: 12) {
                                    ForEach(emojis, id: \.self) { emoji in
                                        Button(action: { selectedEmoji = emoji }) {
                                            Text(emoji)
                                                .font(.title)
                                                .padding(8)
                                                .background(
                                                    Circle()
                                                        .fill(selectedEmoji == emoji ? themeManager.primaryColor.opacity(0.3) : Color.clear)
                                                )
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Name
                        GlassCard {
                            VStack(alignment: .leading, spacing: 8) {
                                Text("Tên *")
                                    .font(themeManager.captionFont())
                                    .foregroundColor(themeManager.textSecondaryColor)
                                
                                TextField("VD: Bé Bi", text: $name)
                                    .foregroundColor(themeManager.textPrimaryColor)
                            }
                            .padding(16)
                        }
                        
                        // Birth year & Weight
                        HStack(spacing: 12) {
                            GlassCard {
                                VStack(alignment: .leading, spacing: 8) {
                                    Text("Năm sinh")
                                        .font(themeManager.captionFont())
                                        .foregroundColor(themeManager.textSecondaryColor)
                                    
                                    TextField("2000", text: $birthYear)
                                        .keyboardType(.numberPad)
                                        .foregroundColor(themeManager.textPrimaryColor)
                                }
                                .padding(16)
                            }
                            
                            GlassCard {
                                VStack(alignment: .leading, spacing: 8) {
                                    Text("Cân nặng (kg)")
                                        .font(themeManager.captionFont())
                                        .foregroundColor(themeManager.textSecondaryColor)
                                    
                                    TextField("60", text: $weight)
                                        .keyboardType(.decimalPad)
                                        .foregroundColor(themeManager.textPrimaryColor)
                                }
                                .padding(16)
                            }
                        }
                        
                        // Allergies
                        GlassCard {
                            VStack(alignment: .leading, spacing: 8) {
                                Text("Dị ứng thuốc")
                                    .font(themeManager.captionFont())
                                    .foregroundColor(themeManager.textSecondaryColor)
                                
                                TextField("VD: Penicillin, Aspirin…", text: $allergies)
                                    .foregroundColor(themeManager.textPrimaryColor)
                            }
                            .padding(16)
                        }
                        
                        // Conditions
                        GlassCard {
                            VStack(alignment: .leading, spacing: 8) {
                                Text("Bệnh lý mạn tính")
                                    .font(themeManager.captionFont())
                                    .foregroundColor(themeManager.textSecondaryColor)
                                
                                TextField("VD: Cao huyết áp, Tiểu đường…", text: $conditions)
                                    .foregroundColor(themeManager.textPrimaryColor)
                            }
                            .padding(16)
                        }
                        
                        // Pregnancy toggles
                        GlassCard {
                            VStack(spacing: 0) {
                                Toggle(isOn: $isPregnant) {
                                    HStack {
                                        Text("🤰")
                                        Text("Đang mang thai")
                                            .foregroundColor(themeManager.textPrimaryColor)
                                    }
                                }
                                .padding(16)
                                
                                Divider()
                                
                                Toggle(isOn: $isBreastfeeding) {
                                    HStack {
                                        Text("🤱")
                                        Text("Đang cho con bú")
                                            .foregroundColor(themeManager.textPrimaryColor)
                                    }
                                }
                                .padding(16)
                            }
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle("Thêm thành viên")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Hủy") { dismiss() }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Lưu") {
                        // Save member
                        dismiss()
                    }
                    .disabled(name.isEmpty)
                }
            }
        }
    }
}

// MARK: - Helper Types
struct FamilyMember: Identifiable {
    let id: Int64
    let name: String
    let emoji: String
    let age: Int?
    let allergies: String
    let isPregnant: Bool
    let isBreastfeeding: Bool
}

#Preview {
    MembersView()
        .environmentObject(ThemeManager())
}
