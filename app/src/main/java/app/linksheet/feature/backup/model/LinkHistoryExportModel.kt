package app.linksheet.feature.backup.model

import app.linksheet.feature.backup.api.ExportModel
import fe.linksheet.module.database.entity.LinkHistory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface LinkHistoryExportModel : ExportModel

@Serializable
@SerialName("LinkHistoryExportModelV1")
data class LinkHistoryExportModelV1(
    val id: String,
    val url: String,
    val host: String,
    val packageName: String,
    val timestamp: Long,
) : LinkHistoryExportModel

fun LinkHistory.toExportModel(): LinkHistoryExportModel {
    return LinkHistoryExportModelV1(id, url, host, packageName, timestamp)
}

fun LinkHistoryExportModel.fromExportModel(): LinkHistory {
    return when (this) {
        is LinkHistoryExportModelV1 -> LinkHistory(
            id = id,
            url = url,
            host = host,
            packageName = packageName,
            timestamp = timestamp
        )
    }
}
