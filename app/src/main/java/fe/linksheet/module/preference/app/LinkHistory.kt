package fe.linksheet.module.preference.app

import app.linksheet.api.PreferenceRegistry

class LinkHistory(registry: PreferenceRegistry) {
    val recordLinkHistory = registry.boolean("record_link_history", true)
    val recordPrivateBrowsing = registry.boolean("record_private_browsing_link_history", false)
    val maxHistoryEntries = registry.int("max_link_history_entries", 500)
}
