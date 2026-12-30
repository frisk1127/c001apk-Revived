package com.example.c001apk.compose.ui.component.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector

private fun VariableSymbol.medium(): ImageVector = toImageVector(weight = SymbolWeights.Medium)
private fun VariableSymbol.demibold(): ImageVector = toImageVector(weight = SymbolWeights.Demibold)
private fun VariableSymbol.regular(): ImageVector = toImageVector(weight = SymbolWeights.Regular)

/** Cached HyperOS 4 variable symbol icons for Miuix components and native Views. */
object MiuixSymbols {
    val Back by lazy { MiuixIcons.Symbol.Back.medium() }
    val ChevronForward by lazy { MiuixIcons.Symbol.ChevronForward.medium() }
    val ArrowRight by lazy { MiuixIcons.Symbol.ChevronForward.medium() }
    val Search by lazy { MiuixIcons.Symbol.Search.medium() }
    val Close by lazy { MiuixIcons.Symbol.Close1.medium() }
    val Ok by lazy { MiuixIcons.Symbol.Ok.medium() }
    val Add by lazy { MiuixIcons.Symbol.Add.medium() }
    val AddCircle by lazy { MiuixIcons.Symbol.AddCircle.medium() }
    val More by lazy { MiuixIcons.Symbol.More.medium() }
    val ExpandMore by lazy { MiuixIcons.Symbol.ExpandMore1.medium() }
    val Sort by lazy { MiuixIcons.Symbol.Sort1.medium() }
    val Home by lazy { AppGlyphs.Home }
    val HomeSelected by lazy { AppGlyphs.HomeFilled }
    val Settings by lazy { MiuixIcons.Symbol.Settings.medium() }
    val SettingsSelected by lazy { MiuixIcons.Symbol.Settings.demibold() }
    val Messages by lazy { MiuixIcons.Symbol.Messages.medium() }
    val Reply by lazy { MiuixIcons.Symbol.Reply.medium() }
    val Send by lazy { MiuixIcons.Symbol.Send.medium() }
    val Clear by lazy { MiuixIcons.Symbol.Clear.medium() }
    val Notes by lazy { MiuixIcons.Symbol.Notes.medium() }
    val Download by lazy { MiuixIcons.Symbol.Download.medium() }
    val UploadCloud by lazy { MiuixIcons.Symbol.UploadCloud.medium() }
    val Image by lazy { MiuixIcons.Symbol.Image.medium() }
    val Photos by lazy { MiuixIcons.Symbol.Photos.medium() }
    val Email by lazy { MiuixIcons.Symbol.Email.medium() }
    val Contacts by lazy { MiuixIcons.Symbol.Contacts.medium() }
    val ContactsCircle by lazy { MiuixIcons.Symbol.ContactsCircle.medium() }
    val ContactsCircleSelected by lazy { MiuixIcons.Symbol.ContactsCircle.demibold() }
    val Recent by lazy { MiuixIcons.Symbol.Recent.medium() }
    val RecentRegular by lazy { MiuixIcons.Symbol.Recent.regular() }
    val Update by lazy { MiuixIcons.Symbol.Update.medium() }
    val Link by lazy { MiuixIcons.Symbol.Link.medium() }
    val Share by lazy { MiuixIcons.Symbol.Share.medium() }
    val Blocklist by lazy { MiuixIcons.Symbol.Blocklist.medium() }
    val Info by lazy { MiuixIcons.Symbol.Info.medium() }
    val Help by lazy { MiuixIcons.Symbol.Help.medium() }
    val Folder by lazy { MiuixIcons.Symbol.Folder.medium() }
    val Backup by lazy { MiuixIcons.Symbol.Backup.medium() }
    val Theme by lazy { MiuixIcons.Symbol.Theme.medium() }
    val Tune by lazy { MiuixIcons.Symbol.Tune.medium() }
    val Show by lazy { MiuixIcons.Symbol.Show.medium() }
    val Hide by lazy { MiuixIcons.Symbol.Hide.medium() }
    val Location by lazy { MiuixIcons.Symbol.Location.medium() }
    val Favorites by lazy { MiuixIcons.Symbol.Favorites.medium() }
    val Delete by lazy { MiuixIcons.Symbol.Delete.medium() }
    val File by lazy { MiuixIcons.Symbol.File.medium() }
    val Report by lazy { MiuixIcons.Symbol.Report.medium() }
    val Copy by lazy { MiuixIcons.Symbol.Copy.medium() }
    val Pin by lazy { MiuixIcons.Symbol.Pin.medium() }
    val ListView by lazy { MiuixIcons.Symbol.ListView.medium() }
    val GridView by lazy { MiuixIcons.Symbol.GridView.medium() }
    val HapticIntensity by lazy { MiuixIcons.Symbol.HapticIntensity.medium() }
    val AppData by lazy { MiuixIcons.Symbol.AppData.medium() }
    val Reset by lazy { MiuixIcons.Symbol.Reset.medium() }
    val Notifications by lazy { MiuixIcons.Symbol.Notifications.medium() }
    val Gift by lazy { MiuixIcons.Symbol.Gift.medium() }
    val TouchHaptics by lazy { AppGlyphs.Touch }
    val Smile by lazy { MiuixIcons.Symbol.Smile.medium() }
}

/** Resolves shared action semantics to the active design system's actual glyphs. */
internal fun miuixIcon(vector: ImageVector): ImageVector {
    val name = vector.name
    if (name == "Swatch") return MiuixSymbols.Theme
    if (!name.startsWith("Filled.") && !name.startsWith("Outlined.") &&
        !name.startsWith("Rounded.") && !name.startsWith("AutoMirrored.")) return vector
    return when (name.substringAfterLast('.')) {
        "ArrowBack" -> MiuixSymbols.Back
        "ArrowForwardIos", "ArrowRight", "KeyboardArrowRight", "ChevronRight" -> MiuixSymbols.ChevronForward
        "Search" -> MiuixSymbols.Search
        "Close", "Clear", "Cancel" -> MiuixSymbols.Close
        "Check" -> MiuixSymbols.Ok
        "Add" -> MiuixSymbols.Add
        "AddCircleOutline" -> MiuixSymbols.AddCircle
        "MoreVert" -> MiuixSymbols.More
        "ExpandMore" -> MiuixSymbols.ExpandMore
        "DragHandle" -> MiuixSymbols.Sort
        "Home" -> if (name.startsWith("Filled.")) MiuixSymbols.HomeSelected else MiuixSymbols.Home
        "Settings" -> if (name.startsWith("Filled.")) MiuixSymbols.SettingsSelected else MiuixSymbols.Settings
        "Message", "ChatBubbleOutline" -> if (name.contains("Outlined")) MiuixSymbols.Reply else MiuixSymbols.Messages
        "Reply" -> MiuixSymbols.Reply
        "Send" -> MiuixSymbols.Send
        "Backspace" -> MiuixSymbols.Clear
        "Feed" -> MiuixSymbols.Notes
        "Download" -> MiuixSymbols.Download
        "Upload" -> MiuixSymbols.UploadCloud
        "Image", "AddPhotoAlternate", "ImageAspectRatio" -> MiuixSymbols.Image
        "PhotoLibrary" -> MiuixSymbols.Photos
        "Mail" -> MiuixSymbols.Email
        "SupervisorAccount", "PersonAdd" -> MiuixSymbols.Contacts
        "Person" -> if (name.startsWith("Filled.")) MiuixSymbols.ContactsCircleSelected else MiuixSymbols.ContactsCircle
        "History", "Schedule" -> MiuixSymbols.Recent
        "Update", "SystemUpdate" -> MiuixSymbols.Update
        "Link" -> MiuixSymbols.Link
        "Share" -> MiuixSymbols.Share
        "Block" -> MiuixSymbols.Blocklist
        "Info", "ErrorOutline" -> MiuixSymbols.Info
        "HelpOutline" -> MiuixSymbols.Help
        "Source", "Bookmarks" -> MiuixSymbols.Folder
        "Archive" -> MiuixSymbols.Backup
        "ClearAll", "CleaningServices" -> MiuixSymbols.Clear
        "Palette", "Swatch", "FormatColorFill", "InvertColors" -> MiuixSymbols.Theme
        "Tune" -> MiuixSymbols.Tune
        "Visibility" -> MiuixSymbols.Show
        "VisibilityOff" -> MiuixSymbols.Hide
        "MyLocation" -> MiuixSymbols.Location
        "FavoriteBorder", "CollectionsBookmark" -> MiuixSymbols.Favorites
        "PushPin" -> MiuixSymbols.Pin
        "DashboardCustomize" -> MiuixSymbols.GridView
        "Storage" -> MiuixSymbols.AppData
        "CompareArrows" -> MiuixSymbols.Sort
        "ThumbUp", "ThumbUpOffAlt" -> AppGlyphs.Like
        "ThumbUpAlt" -> AppGlyphs.LikeFilled
        "EmojiEmotions" -> MiuixSymbols.Smile
        "Smartphone", "DeveloperMode" -> AppGlyphs.Device
        "AllInclusive" -> AppGlyphs.Infinity
        "Code" -> AppGlyphs.Code
        "ForkRight" -> AppGlyphs.Fork
        "DarkMode" -> AppGlyphs.Moon
        "TextFields" -> AppGlyphs.TextSize
        "TouchApp" -> MiuixSymbols.HapticIntensity
        "CardGiftcard" -> MiuixSymbols.Gift
        "Notifications" -> MiuixSymbols.Notifications
        "StarOutline" -> AppGlyphs.Star
        "AlternateEmail" -> AppGlyphs.Mention
        "TravelExplore" -> AppGlyphs.Globe
        "ArrowUpward" -> AppGlyphs.BackToTop
        "Logout" -> AppGlyphs.Logout
        else -> vector
    }
}

/** Product actions without an equivalent in the pinned Miuix icon set. */
object AppGlyphs {
    private fun glyph(name: String, path: String, filled: Boolean = false): ImageVector =
        ImageVector.Builder("App.$name", 24.dp, 24.dp, 24f, 24f).addPath(
            pathData = PathParser().parsePathString(path).toNodes(),
            fill = if (filled) SolidColor(Color.Black) else null,
            stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
        ).build()

    private const val LikePath = "M8 10 L12 4 Q13 2 14 4 Q15 6 13 10 H19 Q21 10 20.5 12 L19 19 Q18.8 20 17 20 H8 Z M4 10 H8 V20 H4 Z"
    val Like by lazy { glyph("Like", LikePath) }
    val LikeFilled by lazy { glyph("LikeFilled", LikePath, true) }
    val Emoji by lazy { glyph("Emoji", "M21 12 A9 9 0 1 1 3 12 A9 9 0 1 1 21 12 M8 9 H8.1 M16 9 H16.1 M8 14 Q12 19 16 14") }
    val Device by lazy { glyph("Device", "M8 3 H16 Q18 3 18 5 V19 Q18 21 16 21 H8 Q6 21 6 19 V5 Q6 3 8 3 Z M10 5 H14 M11 18.5 H13") }
    val Infinity by lazy { glyph("Infinity", "M12 12 C9 8 8 7 6 7 C0 7 0 17 6 17 C8 17 9 16 12 12 C15 8 16 7 18 7 C24 7 24 17 18 17 C16 17 15 16 12 12") }
    val Code by lazy { glyph("Code", "M8 6 L3 12 L8 18 M16 6 L21 12 L16 18 M14 4 L10 20") }
    val Fork by lazy { glyph("Fork", "M7 21 V4 M4 7 L7 4 L10 7 M7 15 C7 11 16 16 17 8 M14 10 L17 7 L20 10") }
    val Moon by lazy { glyph("Moon", "M18 16 A9 9 0 0 1 8 4 A9 9 0 1 0 20 15 Z") }
    val TextSize by lazy { glyph("TextSize", "M3 6 H15 M9 6 V20 M17 11 H23 M20 11 V20") }
    val Touch by lazy { glyph("Touch", "M10 12 V6 C10 3 14 3 14 6 V11 C16 9 17 12 18 12 C21 11 22 14 21 17 L19 21 H11 L6 15 C4 12 6 11 8 13 L10 15 M5 7 C4 2 10 0 14 2 M18 4 L19 7") }
    val Gift by lazy { glyph("Gift", "M4 10 H20 V21 H4 Z M3 7 H21 V11 H3 Z M12 7 V21 M12 7 C5 8 4 3 7 3 C9 3 11 5 12 7 C13 5 15 3 17 3 C20 3 19 8 12 7") }
    val Bell by lazy { glyph("Bell", "M5 17 Q7 14 7 9 C7 2 17 2 17 9 Q17 14 19 17 Z M10 20 Q12 23 14 20 M12 2 V4") }
    val Star by lazy { glyph("Star", "M12 3 L15 9 L22 10 L17 15 L18 22 L12 18.5 L6 22 L7 15 L2 10 L9 9 Z") }
    val Mention by lazy { glyph("Mention", "M16 8 V15 C16 19 22 16 21 11 C20 0 3 1 3 12 C3 21 13 23 18 19 M16 12 C16 5 8 7 8 12 C8 19 16 17 16 12") }
    val Globe by lazy { glyph("Globe", "M21 12 A9 9 0 1 1 3 12 A9 9 0 1 1 21 12 M3 12 H21 M12 3 C6 8 6 16 12 21 C18 16 18 8 12 3") }
    val BackToTop by lazy { glyph("BackToTop", "M5 4 H19 M6 13 L12 7 L18 13 M12 7 V21") }
    val DragGrip by lazy { glyph("DragGrip", "M8 5 H8.1 M16 5 H16.1 M8 12 H8.1 M16 12 H16.1 M8 19 H8.1 M16 19 H16.1") }
    val Topic by lazy { glyph("Topic", "M9 3 L7 21 M17 3 L15 21 M4 9 H21 M3 16 H20") }
    val Logout by lazy { glyph("Logout", "M10 4 H5 V20 H10 M9 12 H21 M17 8 L21 12 L17 16") }
    private const val HomePath = "M4 11 L12 4 L20 11 V19 Q20 20 19 20 H14 V14 H10 V20 H5 Q4 20 4 19 Z"
    val Home by lazy { glyph("Home", HomePath) }
    val HomeFilled by lazy { glyph("HomeFilled", HomePath, true) }
}
