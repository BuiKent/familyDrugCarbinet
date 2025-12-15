import SwiftUI

struct MembersView: View {
    @Environment(\.dismiss) var dismiss
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = MembersViewModel()
    @State private var showAddMember = false
    @State private var memberToDelete: FamilyMember?
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                if viewModel.isLoading {
                    LoadingView()
                } else if viewModel.members.isEmpty {
                    EmptyStateView(
                        icon: "person.2",
                        title: L10n.Members.noMembers,
                        message: L10n.Members.noMembersDesc,
                        action: { showAddMember = true },
                        actionLabel: L10n.Members.add
                    )
                } else {
                    ScrollView {
                        LazyVStack(spacing: 12) {
                            ForEach(viewModel.members) { member in
                                MemberCard(
                                    member: member,
                                    onDelete: { memberToDelete = member }
                                )
                            }
                        }
                        .padding()
                    }
                }
            }
            .navigationTitle(L10n.Members.title)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L10n.done) { dismiss() }
                        .foregroundColor(themeManager.primaryColor)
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
                    .environmentObject(themeManager)
            }
            .alert(L10n.Alert.deleteMember, isPresented: .constant(memberToDelete != nil)) {
                Button(L10n.cancel, role: .cancel) {
                    memberToDelete = nil
                }
                Button(L10n.delete, role: .destructive) {
                    if let member = memberToDelete {
                        Task {
                            _ = await viewModel.deleteMember(id: member.id)
                        }
                    }
                    memberToDelete = nil
                }
            } message: {
                Text(L10n.Alert.deleteMemberDesc)
            }
        }
    }
}

// MARK: - Member Card
struct MemberCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let member: FamilyMember
    let onDelete: () -> Void
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                // Avatar
                ZStack {
                    Circle()
                        .fill(themeManager.primaryColor.opacity(0.15))
                        .frame(width: 56, height: 56)
                    
                    Text(member.emoji)
                        .font(.largeTitle)
                }
                
                // Info
                VStack(alignment: .leading, spacing: 4) {
                    Text(member.name)
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    HStack(spacing: 8) {
                        if let age = member.age {
                            Label(L10n.Members.yearsOld(age), systemImage: "calendar")
                        }
                        
                        if member.isPregnant {
                            Label(L10n.Members.pregnant, systemImage: "heart.fill")
                                .foregroundColor(.pink)
                        }
                        
                        if member.isBreastfeeding {
                            Label(L10n.Members.breastfeeding, systemImage: "drop.fill")
                                .foregroundColor(.blue)
                        }
                    }
                    .font(.caption)
                    .foregroundColor(themeManager.textSecondaryColor)
                    
                    if !member.allergies.isEmpty {
                        HStack(spacing: 4) {
                            Image(systemName: "exclamationmark.triangle.fill")
                                .foregroundColor(.orange)
                            Text(member.allergies)
                        }
                        .font(.caption)
                        .foregroundColor(.orange)
                    }
                }
                
                Spacer()
                
                // Delete button
                Button(action: onDelete) {
                    Image(systemName: "trash")
                        .foregroundColor(themeManager.errorColor)
                }
                .buttonStyle(.plain)
            }
            .padding(16)
        }
    }
}

// MARK: - Add Member View
struct AddMemberView: View {
    @Environment(\.dismiss) var dismiss
    @EnvironmentObject var themeManager: ThemeManager
    
    @State private var name = ""
    @State private var emoji = "👤"
    @State private var birthYear = ""
    @State private var weight = ""
    @State private var allergies = ""
    @State private var conditions = ""
    @State private var isPregnant = false
    @State private var isBreastfeeding = false
    @State private var isSaving = false
    
    private let emojis = ["👶", "👧", "👦", "👩", "👨", "👵", "👴", "🧒", "👤"]
    
    var canSave: Bool {
        !name.trimmingCharacters(in: .whitespaces).isEmpty
    }
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 24) {
                        avatarSelector
                        nameSection
                        infoSection
                        allergySection
                        specialSection
                    }
                    .padding()
                }
                
                if isSaving {
                    Color.black.opacity(0.3)
                        .ignoresSafeArea()
                    LoadingView()
                }
            }
            .navigationTitle(L10n.Members.add)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L10n.cancel) { dismiss() }
                        .foregroundColor(themeManager.primaryColor)
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L10n.save) {
                        saveMember()
                    }
                    .foregroundColor(themeManager.primaryColor)
                    .disabled(!canSave)
                }
            }
        }
    }
    
    private var avatarSelector: some View {
        VStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(themeManager.primaryColor.opacity(0.15))
                    .frame(width: 80, height: 80)
                
                Text(emoji)
                    .font(.system(size: 48))
            }
            
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(emojis, id: \.self) { e in
                        Button(action: { emoji = e }) {
                            Text(e)
                                .font(.title)
                                .padding(8)
                                .background(
                                    Circle()
                                        .fill(emoji == e ? themeManager.primaryColor.opacity(0.2) : Color.clear)
                                )
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }
    
    private var nameSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(L10n.Members.name)
                .font(themeManager.captionFont())
                .foregroundColor(themeManager.textSecondaryColor)
            
            TextField(L10n.Members.namePlaceholder, text: $name)
                .textFieldStyle(GlassTextFieldStyle())
        }
    }
    
    private var infoSection: some View {
        HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 8) {
                Text(L10n.Members.birthYear)
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
                
                TextField("2020", text: $birthYear)
                    .textFieldStyle(GlassTextFieldStyle())
                    .keyboardType(.numberPad)
            }
            
            VStack(alignment: .leading, spacing: 8) {
                Text(L10n.Members.weight)
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
                
                TextField("60", text: $weight)
                    .textFieldStyle(GlassTextFieldStyle())
                    .keyboardType(.decimalPad)
            }
        }
    }
    
    private var allergySection: some View {
        VStack(spacing: 16) {
            VStack(alignment: .leading, spacing: 8) {
                Text(L10n.Members.allergies)
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
                
                TextField(L10n.Members.allergiesPlaceholder, text: $allergies, axis: .vertical)
                    .textFieldStyle(GlassTextFieldStyle())
                    .lineLimit(2...4)
            }
            
            VStack(alignment: .leading, spacing: 8) {
                Text(L10n.Members.conditions)
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
                
                TextField(L10n.Members.conditionsPlaceholder, text: $conditions, axis: .vertical)
                    .textFieldStyle(GlassTextFieldStyle())
                    .lineLimit(2...4)
            }
        }
    }
    
    private var specialSection: some View {
        GlassCard {
            VStack(spacing: 0) {
                Toggle(L10n.Members.pregnant, isOn: $isPregnant)
                    .tint(themeManager.primaryColor)
                    .padding(16)
                
                Divider()
                
                Toggle(L10n.Members.breastfeeding, isOn: $isBreastfeeding)
                    .tint(themeManager.primaryColor)
                    .padding(16)
            }
        }
    }
    
    private func saveMember() {
        isSaving = true
        
        // TODO: Save using SharedBridge
        DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
            isSaving = false
            dismiss()
        }
    }
}

// MARK: - Family Member Model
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
