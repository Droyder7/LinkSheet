package fe.linksheet.module.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import app.linksheet.api.database.BaseDao
import app.linksheet.api.database.UserDataDao
import fe.linksheet.module.database.entity.LinkHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkHistoryDao : BaseDao<LinkHistory>, UserDataDao {
    @Query("SELECT * FROM ${LinkHistory.TABLE_NAME} ORDER BY timestamp DESC")
    override fun getAll(): Flow<List<LinkHistory>>

    @Query("DELETE FROM ${LinkHistory.TABLE_NAME}")
    override suspend fun deleteAll()

    @Query("DELETE FROM ${LinkHistory.TABLE_NAME} WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query(
        "DELETE FROM ${LinkHistory.TABLE_NAME} WHERE id NOT IN " +
                "(SELECT id FROM ${LinkHistory.TABLE_NAME} ORDER BY timestamp DESC LIMIT :maxEntries)"
    )
    suspend fun prune(maxEntries: Int)

    @Query("UPDATE ${LinkHistory.TABLE_NAME} SET raindrop_saved = 1, raindrop_id = :raindropId WHERE id = :id")
    suspend fun markRaindropSaved(id: String, raindropId: String)

    @Query("UPDATE ${LinkHistory.TABLE_NAME} SET raindrop_saved = 0, raindrop_id = NULL WHERE id = :id")
    suspend fun markRaindropUnsaved(id: String)
}
