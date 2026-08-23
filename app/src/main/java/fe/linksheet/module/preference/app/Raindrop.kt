package fe.linksheet.module.preference.app

import app.linksheet.api.PreferenceRegistry
import app.linksheet.api.SensitivePreference

class Raindrop(registry: PreferenceRegistry) {
    @SensitivePreference
    val apiToken = registry.string("raindrop_api_token")
}
