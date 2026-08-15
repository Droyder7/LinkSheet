package fe.linksheet.module.preference.app

import app.linksheet.api.PreferenceRegistry

class LinkHistory(registry: PreferenceRegistry) {
    val recordPrivateBrowsing = registry.boolean("record_private_browsing_link_history", false)
}
