package hrln.interactive.sidekit.design

import hrln.interactive.sidekit.design.canvas.SidephoneCanvas
import org.junit.Assert.assertEquals
import org.junit.Test

class SidephoneCanvasTest {
    @Test fun `sidephone panel maps one figma px to one physical px`() {
        assertEquals(1f, SidephoneCanvas.density(480, 640), 0f)
    }

    @Test fun `higher resolution panels scale the canvas uniformly`() {
        assertEquals(2f, SidephoneCanvas.density(960, 1280), 0f)
    }

    @Test fun `other aspect ratios letterbox to the smaller axis`() {
        // 1080 x 2400 phone: width limits (2.25) before height (3.75).
        assertEquals(2.25f, SidephoneCanvas.density(1080, 2400), 0f)
    }
}
