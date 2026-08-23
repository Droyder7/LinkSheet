package fe.linksheet.module.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = LinkHistory.TABLE_NAME,
    indices = [(Index("timestamp"))]
)
data class LinkHistory(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val url: String,
    val host: String,
    @ColumnInfo(name = "packageName") val packageName: String,
    val timestamp: Long,
    @ColumnInfo(name = "private", defaultValue = "0") val privateBrowsing: Boolean = false,
    @ColumnInfo(name = "raindrop_saved", defaultValue = "0") val raindropSaved: Boolean = false,
    @ColumnInfo(name = "raindrop_id") val raindropId: String? = null,
) {
    companion object {
        const val TABLE_NAME = "link_history"
    }
}
