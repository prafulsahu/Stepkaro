package com.socialsellers.stepkaro.models.product.all

data class Thumbnail(
    val alternativeText: String?,
    val caption: String?,
    val createdAt: String,
    val ext: String,
    val folderPath: String,
    val formats: Formats,
    val hash: String,
    val height: Int,
    val id: Int,
    val mime: String,
    val name: String,
    val previewUrl: Any,
    val provider: String,
    val provider_metadata: Any,
    val size: Double,
    val updatedAt: String,
    val url: String,
    val width: Int
)

fun com.socialsellers.stepkaro.models.product.search.ThumbnailX.toThumbnail(): Thumbnail {
    return Thumbnail(
        alternativeText = this.alternativeText,
        caption = this.caption,
        createdAt = this.createdAt,
        ext = this.formats.thumbnail.ext,
        folderPath = "", // You need to provide appropriate value for folderPath
        formats = Formats(
            large = FormatDetails(
                "",
                "",
                0,
                "",
                "",
                0.0,
                "",
                0
            ), // Provide appropriate values for large format
            medium = FormatDetails(
                "",
                "",
                0,
                "",
                "",
                0.0,
                "",
                0
            ), // Provide appropriate values for medium format
            small = FormatDetails(
                "",
                "",
                0,
                "",
                "",
                0.0,
                "",
                0
            ), // Provide appropriate values for small format
            thumbnail = FormatDetails(
                ext = this.formats.thumbnail.ext,
                hash = this.formats.thumbnail.hash,
                height = this.formats.thumbnail.height,
                mime = this.formats.thumbnail.mime,
                name = this.formats.thumbnail.name,
                size = this.formats.thumbnail.size,
                url = this.formats.thumbnail.url,
                width = this.formats.thumbnail.width
            )
        ),
        hash = "", // You need to provide appropriate value for hash
        height = 0, // You need to provide appropriate value for height
        id = this.id,
        mime = "", // You need to provide appropriate value for mime
        name = this.name,
        previewUrl = "", // You need to provide appropriate value for previewUrl
        provider = this.provider,
        provider_metadata = "", // You need to provide appropriate value for provider_metadata
        size = 0.0, // You need to provide appropriate value for size
        updatedAt = this.createdAt, // Assuming updatedAt is same as createdAt
        url = this.url,
        width = 0 // You need to provide appropriate value for width
    )
}