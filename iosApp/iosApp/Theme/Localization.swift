import Foundation

// MARK: - String Localization Extension
extension String {
    /// Returns the localized string for the given key
    var localized: String {
        NSLocalizedString(self, comment: "")
    }
    
    /// Returns the localized string with format arguments
    func localized(with arguments: CVarArg...) -> String {
        String(format: self.localized, arguments: arguments)
    }
}

// MARK: - Localized String Keys
/// Type-safe localization keys
enum L10n {
    // MARK: - Common
    static let appName = "app_name".localized
    static let ok = "ok".localized
    static let cancel = "cancel".localized
    static let save = "save".localized
    static let delete = "delete".localized
    static let edit = "edit".localized
    static let add = "add".localized
    static let done = "done".localized
    static let back = "back".localized
    static let next = "next".localized
    static let close = "close".localized
    static let search = "search".localized
    static let loading = "loading".localized
    static let error = "error".localized
    static let success = "success".localized
    static let warning = "warning".localized
    static let confirm = "confirm".localized
    static let yes = "yes".localized
    static let no = "no".localized
    
    // MARK: - Navigation
    enum Nav {
        static let home = "nav_home".localized
        static let schedule = "nav_schedule".localized
        static let scan = "nav_scan".localized
        static let history = "nav_history".localized
        static let settings = "nav_settings".localized
    }
    
    // MARK: - Home
    enum Home {
        static let title = "home_title".localized
        static let greeting = "home_greeting".localized
        static let subtitle = "home_subtitle".localized
        static let addCabinet = "home_add_cabinet".localized
        static let all = "home_all".localized
        static let expiringSoon = "home_expiring_soon".localized
        static let expired = "home_expired".localized
        static let lowStock = "home_low_stock".localized
        static let medicinesInCabinet = "home_medicines_in_cabinet".localized
        static let noMedicines = "home_no_medicines".localized
        static let noMedicinesDesc = "home_no_medicines_desc".localized
        static let scanPrescription = "home_scan_prescription".localized
        static let emergencyKit = "home_emergency_kit".localized
        static let drugReference = "home_drug_reference".localized
    }
    
    // MARK: - Schedule
    enum Schedule {
        static let title = "schedule_title".localized
        static let today = "schedule_today".localized
        static let upcoming = "schedule_upcoming".localized
        static let noScheduleToday = "schedule_no_schedule_today".localized
        static let noScheduleDesc = "schedule_no_schedule_desc".localized
        static let add = "schedule_add".localized
        static func timesPerDay(_ count: Int) -> String {
            "schedule_times_per_day".localized(with: count)
        }
        static let completed = "schedule_completed".localized
        static let pending = "schedule_pending".localized
    }
    
    // MARK: - Scan
    enum Scan {
        static let title = "scan_title".localized
        static let subtitle = "scan_subtitle".localized
        static let cameraPermission = "scan_camera_permission".localized
        static let cameraPermissionDesc = "scan_camera_permission_desc".localized
        static let grantPermission = "scan_grant_permission".localized
        static let gallery = "scan_gallery".localized
        static let flashOff = "scan_flash_off".localized
        static let flashOn = "scan_flash_on".localized
        static let flashAuto = "scan_flash_auto".localized
        static let privacy = "scan_privacy".localized
    }
    
    // MARK: - History
    enum History {
        static let title = "history_title".localized
        static let expiring = "history_expiring".localized
        static let expired = "history_expired".localized
        static let topUsed = "history_top_used".localized
        static let recent = "history_recent".localized
        static let noExpiring = "history_no_expiring".localized
        static let noExpiringDesc = "history_no_expiring_desc".localized
        static let noExpired = "history_no_expired".localized
        static let noExpiredDesc = "history_no_expired_desc".localized
        static let noData = "history_no_data".localized
        static let noDataDesc = "history_no_data_desc".localized
        static let noActivity = "history_no_activity".localized
        static let noActivityDesc = "history_no_activity_desc".localized
        static func usedTimes(_ count: Int) -> String {
            "history_used_times".localized(with: count)
        }
        static func daysLeft(_ count: Int) -> String {
            "history_days_left".localized(with: count)
        }
    }
    
    // MARK: - Settings
    enum Settings {
        static let title = "settings_title".localized
        static let premiumActivated = "settings_premium_activated".localized
        static let premiumThanks = "settings_premium_thanks".localized
        static let upgradePremium = "settings_upgrade_premium".localized
        static let premiumDesc = "settings_premium_desc".localized
        static let appearance = "settings_appearance".localized
        static let darkMode = "settings_dark_mode".localized
        static let premiumUI = "settings_premium_ui".localized
        static let language = "settings_language".localized
        static let family = "settings_family".localized
        static let members = "settings_members".localized
        static func membersCount(_ count: Int) -> String {
            "settings_members_count".localized(with: count)
        }
        static let notifications = "settings_notifications".localized
        static let medicineReminders = "settings_medicine_reminders".localized
        static let expiryAlerts = "settings_expiry_alerts".localized
        static let about = "settings_about".localized
        static let rateApp = "settings_rate_app".localized
        static let contact = "settings_contact".localized
        static let privacy = "settings_privacy".localized
        static let version = "settings_version".localized
    }
    
    // MARK: - Premium
    enum Premium {
        static let title = "premium_title".localized
        static let unlock = "premium_unlock".localized
        static let noAds = "premium_no_ads".localized
        static let noAdsDesc = "premium_no_ads_desc".localized
        static let unlimited = "premium_unlimited".localized
        static let unlimitedDesc = "premium_unlimited_desc".localized
        static let multiMember = "premium_multi_member".localized
        static let multiMemberDesc = "premium_multi_member_desc".localized
        static let smartNotify = "premium_smart_notify".localized
        static let smartNotifyDesc = "premium_smart_notify_desc".localized
        static let cloudBackup = "premium_cloud_backup".localized
        static let cloudBackupDesc = "premium_cloud_backup_desc".localized
        static let lifetime = "premium_lifetime".localized
        static let oneTime = "premium_one_time".localized
        static let buyNow = "premium_buy_now".localized
        static let restore = "premium_restore".localized
    }
    
    // MARK: - Add Medicine
    enum AddMedicine {
        static let title = "add_medicine_title".localized
        static let basicInfo = "add_medicine_basic_info".localized
        static let name = "add_medicine_name".localized
        static let namePlaceholder = "add_medicine_name_placeholder".localized
        static let category = "add_medicine_category".localized
        static let form = "add_medicine_form".localized
        static let activeIngredient = "add_medicine_active_ingredient".localized
        static let searchIngredient = "add_medicine_search_ingredient".localized
        static let suggested = "add_medicine_suggested".localized
        static let manualEntry = "add_medicine_manual_entry".localized
        static let inventory = "add_medicine_inventory".localized
        static let quantity = "add_medicine_quantity".localized
        static let expiry = "add_medicine_expiry".localized
        static let lowStockAlert = "add_medicine_low_stock_alert".localized
        static let whenBelow = "add_medicine_when_below".localized
        static let notes = "add_medicine_notes".localized
        static let notesPlaceholder = "add_medicine_notes_placeholder".localized
    }
    
    // MARK: - Add Schedule
    enum AddSchedule {
        static let title = "add_schedule_title".localized
        static let selectMedicine = "add_schedule_select_medicine".localized
        static func remaining(_ count: Int, _ unit: String) -> String {
            "add_schedule_remaining".localized(with: count, unit)
        }
        static let dosage = "add_schedule_dosage".localized
        static let frequency = "add_schedule_frequency".localized
        static let timesDay = "add_schedule_times_day".localized
        static func time(_ index: Int) -> String {
            "add_schedule_time".localized(with: index)
        }
        static let duration = "add_schedule_duration".localized
        static let limited = "add_schedule_limited".localized
        static let ongoing = "add_schedule_ongoing".localized
        static let days = "add_schedule_days".localized
        static let forWho = "add_schedule_for_who".localized
        static let wholeFamily = "add_schedule_whole_family".localized
    }
    
    // MARK: - Members
    enum Members {
        static let title = "members_title".localized
        static let noMembers = "members_no_members".localized
        static let noMembersDesc = "members_no_members_desc".localized
        static let add = "members_add".localized
        static let name = "members_name".localized
        static let namePlaceholder = "members_name_placeholder".localized
        static let birthYear = "members_birth_year".localized
        static let weight = "members_weight".localized
        static let allergies = "members_allergies".localized
        static let allergiesPlaceholder = "members_allergies_placeholder".localized
        static let conditions = "members_conditions".localized
        static let conditionsPlaceholder = "members_conditions_placeholder".localized
        static let pregnant = "members_pregnant".localized
        static let breastfeeding = "members_breastfeeding".localized
        static func yearsOld(_ age: Int) -> String {
            "members_years_old".localized(with: age)
        }
    }
    
    // MARK: - Medicine Forms
    enum Form {
        static let tablet = "form_tablet".localized
        static let capsule = "form_capsule".localized
        static let syrup = "form_syrup".localized
        static let powder = "form_powder".localized
        static let injection = "form_injection".localized
        static let patch = "form_patch".localized
        static let drops = "form_drops".localized
        static let cream = "form_cream".localized
    }
    
    // MARK: - Categories
    enum Category {
        static let painRelief = "category_pain_relief".localized
        static let antibiotic = "category_antibiotic".localized
        static let vitamin = "category_vitamin".localized
        static let cough = "category_cough".localized
        static let digestive = "category_digestive".localized
        static let allergy = "category_allergy".localized
        static let heart = "category_heart".localized
        static let diabetes = "category_diabetes".localized
        static let other = "category_other".localized
    }
    
    // MARK: - Alerts
    enum Alert {
        static let deleteMedicine = "alert_delete_medicine".localized
        static let deleteMedicineDesc = "alert_delete_medicine_desc".localized
        static let deleteMember = "alert_delete_member".localized
        static let deleteMemberDesc = "alert_delete_member_desc".localized
        static let deleteCabinet = "alert_delete_cabinet".localized
        static let deleteCabinetDesc = "alert_delete_cabinet_desc".localized
        static let expiredMedicine = "alert_expired_medicine".localized
        static let expiredMedicineDesc = "alert_expired_medicine_desc".localized
        static let lowStock = "alert_low_stock".localized
        static func lowStockDesc(_ name: String, _ count: Int, _ unit: String) -> String {
            "alert_low_stock_desc".localized(with: name, count, unit)
        }
    }
    
    // MARK: - Time
    enum Time {
        static let justNow = "time_just_now".localized
        static func minutesAgo(_ count: Int) -> String {
            "time_minutes_ago".localized(with: count)
        }
        static func hoursAgo(_ count: Int) -> String {
            "time_hours_ago".localized(with: count)
        }
        static let yesterday = "time_yesterday".localized
        static func daysAgo(_ count: Int) -> String {
            "time_days_ago".localized(with: count)
        }
    }
}
