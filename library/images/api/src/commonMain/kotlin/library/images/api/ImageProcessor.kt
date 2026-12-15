package library.images.api

interface ImageProcessor {
    suspend fun squareThumbnail(imageUri: String, maxSide: Int): ByteArray

    sealed interface Error {
        class Unreadable :
            Exception(),
            Error
    }
}
