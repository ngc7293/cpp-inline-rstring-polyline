package ca.davidbourgault.cppinlinerstring.polyline

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.openapi.util.IconLoader
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiLanguageInjectionHost
import java.net.URLEncoder
import javax.swing.Icon

class PolylineLineMarkerProvider : LineMarkerProvider {

    companion object {
        private val BASE_URL = "https://david-bourgault-ca-map.david-bourgault.workers.dev/#data="

        private val POLYLINE_REGEX = Regex(
            """^(?:L|u|U|u8)?R"(polyline)\(([\s\S]*)\)\1"$""",
            RegexOption.IGNORE_CASE
        )

        private val ICON: Icon = IconLoader.getIcon("/icons/map.svg", PolylineLineMarkerProvider::class.java)
    }

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        if (element !is PsiLanguageInjectionHost) return null
        val text = element.text ?: return null

        val match = POLYLINE_REGEX.matchEntire(text) ?: return null
        val content = match.groupValues[2]

        val url = BASE_URL + URLEncoder.encode(content, "UTF-8")

        return LineMarkerInfo(
            element,
            element.textRange,
            ICON,
            { "Open polyline in map viewer" },
            { _, _ -> BrowserUtil.browse(url) },
            GutterIconRenderer.Alignment.LEFT,
            { "Open polyline in map viewer" }
        )
    }
}
