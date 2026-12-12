# Keep AppCompat locale holder service and FileProvider intact under R8
-keep class androidx.appcompat.app.AppLocalesMetadataHolderService { *; }
-keep class androidx.core.content.FileProvider { *; }
