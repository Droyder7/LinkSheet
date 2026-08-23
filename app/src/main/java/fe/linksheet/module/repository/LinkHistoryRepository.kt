package fe.linksheet.module.repository

import app.linksheet.feature.backup.api.CommonImport
import app.linksheet.feature.backup.api.ExportableRepository
import app.linksheet.feature.backup.api.ImportSettings
import app.linksheet.feature.backup.model.LinkHistoryExportModel
import app.linksheet.feature.backup.model.fromExportModel
import app.linksheet.feature.backup.model.toExportModel
import fe.linksheet.module.database.dao.LinkHistoryDao
import fe.linksheet.module.database.entity.LinkHistory
import kotlinx.coroutines.flow.Flow
import kotlin.reflect.KClass

class LinkHistoryRepository(
    private val dao: LinkHistoryDao,
    private val maxHistoryEntries: () -> Int,
) : ExportableRepository<LinkHistory, LinkHistoryExportModel> {

    override val modelClass: KClass<LinkHistoryExportModel>
        get() = LinkHistoryExportModel::class

    suspend fun insert(linkHistory: LinkHistory): Long {
        val id = dao.insertReplace(linkHistory)
        prune()
        return id
    }

    fun getAll(): Flow<List<LinkHistory>> {
        return dao.getAll()
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }

    suspend fun deleteById(id: String) {
        dao.deleteById(id)
    }

    suspend fun markRaindropSaved(id: String, raindropId: String) {
        dao.markRaindropSaved(id, raindropId)
    }

    suspend fun markRaindropUnsaved(id: String) {
        dao.markRaindropUnsaved(id)
    }

    suspend fun prune() {
        dao.prune(maxHistoryEntries())
    }

    override suspend fun exportAll(): List<LinkHistoryExportModel> {
        return CommonImport.export(dao) { it.toExportModel() }
    }

    override suspend fun eraseAll() {
        dao.deleteAll()
    }

    override suspend fun import(
        settings: ImportSettings,
        models: List<LinkHistoryExportModel>
    ): List<Pair<LinkHistory, Long>> {
        return CommonImport.import(dao, settings, models) { it.fromExportModel() }
    }
}
