package com.mashiverse.images.playwright.combiners

import com.mashiverse.data.models.img.ImageArgs
import com.mashiverse.utils.helpers.image.toMap
import com.microsoft.playwright.Page

private fun escapeAttr(s: String) = s
    .replace("&", "&amp;")
    .replace("\"", "&quot;")
    .replace("<", "&lt;")

fun prepareHtml(
    urls: List<String>,
    width: Int,
    height: Int,
    isTransparent: Boolean = false
): String {
    val imageTags = urls.mapIndexed { i, url ->
        """
            <div style="position:absolute; inset:0; display:flex; align-items:center; justify-content:center; z-index:$i;">
                <img src="${escapeAttr(url)}" style="width:100%; height:100%; object-fit:contain;" />
            </div>
            """.trimIndent()
    }.joinToString("\n")

    return """
        <!DOCTYPE html>
        <html>
            <head>
                <meta charset="utf-8">
                <style>
                    * {
                        box-sizing: border-box;
                    }
                    img, canvas {
                        /* Force smooth scaling across engines */
                        image-rendering: auto;
                        image-rendering: smooth;
                    }
                </style>
            </head>
            <body style="margin:0; width:${width}px; height:${height}px; background:${if (isTransparent) "transparent" else "#111214"}; overflow:hidden;">
                $imageTags
            </body>
        </html>
        """.trimIndent()
}

/**
 * Adds padding around layers whose aspect ratio is not the standard 0.75 (trait-sized layers).
 * Must run while the layers are still <img> elements (reads naturalWidth/naturalHeight).
 * Broken images resolve instead of hanging forever (onerror).
 */
fun preparePage(
    page: Page,
    args: ImageArgs
) {
    page.evaluate(
        """
        (args) => {
            const imgs = Array.from(document.images);
            return Promise.all(
                imgs.map(img => img.complete
                    ? Promise.resolve()
                    : new Promise(res => { img.onload = res; img.onerror = res; }))
            ).then(() => {
                const padX = (args.IMAGE_WIDTH - args.TRAIT_WIDTH) / 2;
                const padY = (args.IMAGE_HEIGHT - args.TRAIT_HEIGHT) / 2;
                document.querySelectorAll('img').forEach(img => {
                    if (!img.naturalHeight) return;
                    const ratio = img.naturalWidth / img.naturalHeight;
                    if (Math.abs(ratio - 0.75) > 0.01) {
                        img.parentElement.style.padding = `${'$'}{padY}px ${'$'}{padX}px`;
                    }
                });
            });
        }
        """.trimIndent(), args.toMap()
    )
}