// Modified for TG-Cloud, a fork of TeleDrive.
package com.drdisagree.teledrive.domain.model

data class DriveFolder(
    val id: String,
    val parentId: String?,
    val name: String,
    val isHidden: Boolean,
    val isArchived: Boolean,
    val isFavorite: Boolean,
    val isAvailableOffline: Boolean = false,
    val icon: String? = null,
    val trashedAt: Long?,
    val createdAt: Long,
    val modifiedAt: Long,
    val fileCount: Int = 0,
    val folderCount: Int = 0,
    val page: FolderPage? = null,
    /** Id of the file whose thumbnail stands in for the icon. */
    val cover: String? = null
) {
    val isTrashed: Boolean get() = trashedAt != null
}
