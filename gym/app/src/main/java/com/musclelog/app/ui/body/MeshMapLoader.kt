package com.musclelog.app.ui.body

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class MeshMapFile(
    val version: Int = 1,
    val model: String = "z-anatomy-muscles.glb",
    val note: String? = null,
    val meshes: Map<String, String?> = emptyMap()
)

@Singleton
class MeshMapLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cachedFile: MeshMapFile? = null

    fun loadMeshMapFile(): MeshMapFile {
        cachedFile?.let { return it }
        val loaded = runCatching {
            context.assets.open("mesh_map.json").bufferedReader().use { reader ->
                json.decodeFromString<MeshMapFile>(reader.readText())
            }
        }.getOrDefault(MeshMapFile())
        cachedFile = loaded
        return loaded
    }

    /**
     * Full mesh map including null entries (decorative, non-tappable meshes).
     */
    fun loadRawMeshMap(): Map<String, String?> = loadMeshMapFile().meshes

    /**
     * Tappable meshes only (non-null muscle codes).
     */
    fun loadMeshMap(): Map<String, String> =
        loadMeshMapFile().meshes.mapNotNull { (k, v) -> v?.let { k to it } }.toMap()

    fun getModelAssetName(): String =
        loadMeshMapFile().model.ifBlank { "z-anatomy-muscles.glb" }

    fun hasGlbAsset(): Boolean {
        val assetName = getModelAssetName()
        return runCatching {
            context.assets.open(assetName).use { true }
        }.getOrDefault(false)
    }
}
