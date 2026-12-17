import com.treemap.*
import com.treemap.algorithm.Algorithm
import com.treemap.algorithm.AlgorithmFactory
import com.treemap.rendering.Rendering
import com.treemap.rendering.RenderingFactory
import com.treemap.rendering.RenderingFactory.Companion.FLAT
import com.treemap.settings.TreeMapColumnSettings
import com.treemap.settings.TreeMapSettings
import org.mkui.font.crossplatform.CPFont
import org.mkui.palette.PaletteFactory
import org.mkui.swing.HierarchicalComboBox
import org.mkui.swing.Orientation
import org.mkui.swing.SingleSelectionComboBoxModel
import org.mkui.selection.asProperty
import org.molap.dataframe.DataFrame
import org.molap.dataframe.JsonDataFrame
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.Font
import java.io.IOException
import javax.swing.*

object Demo {
    @Throws(IOException::class)
    @JvmStatic
    fun main(args: Array<String>) {
        // tag::licence[]
        // The licence of the library (an app key from the App keys section of the account on treemap.com); without one, the views are marked
        // com.macrofocus.licensing.MacrofocusLicensing.register("MFL1.eyJ...")
        // end::licence[]

        // tag::model[]
        val inputStream = Demo::class.java.getResourceAsStream("Forbes Global 2000 - 2021.json")
        val dataFrame: DataFrame<Int, String, Any?> = JsonDataFrame.fromInputStream(inputStream)
        val treeMap: AbstractTreeMap<Int, String> = DefaultTreeMap(dataFrame)
        val model = treeMap.model
        val settings = model!!.settings

        // General
        settings.rendering = FLAT

        // Group by
        settings.groupByColumns = listOf("Sector", "Industry")

        // Size
        settings.sizeColumn = "Market Value"

        // Color
        settings.colorColumn = "Profits"
        val profitsSettings = settings.getColumnSettings("Profits")
        val negpos = PaletteFactory.instance["negpos"]!!.getPalette()
        val colorMap = model.getColorMap("Profits")
        colorMap!!.palette = negpos
        colorMap.interval!!.setValue(-63.93, 127.86)

        // Label
        val companySettings = settings.getColumnSettings("Company")
        companySettings.labelingFont = CPFont(Font("Helvetica", Font.PLAIN, 9)).nativeFont // 9 points is the minimum size that will be displayed
        companySettings.labelingMinimumCharactersToDisplay = 5
        companySettings.labelingResizeTextToFitShape = true
        companySettings.labelingVerticalAlignment = VerticalAlignment.Center
        companySettings.labelingHorizontalAlignment = HorizontalAlignment.Center

        treeMap.view!!.isShowTiming = true
        // end::model[]

        // tag::component[]
        val configuration = createConfiguration(model, settings)
        val splitPane = JSplitPane(JSplitPane.HORIZONTAL_SPLIT, true, configuration, treeMap.component.nativeComponent)
        val mainPanel = JPanel(BorderLayout())
        mainPanel.add(createGroupBy(Orientation.Horizontal, model, settings), BorderLayout.NORTH)
        mainPanel.add(splitPane)
        val frame = JFrame("TreeMap")
        frame.contentPane.add(mainPanel)
        frame.setSize(1024, 768)
        frame.defaultCloseOperation = WindowConstants.EXIT_ON_CLOSE
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
        // end::component[]
    }

    private fun createConfiguration(model: TreeMapModel<AbstractTreeMapNode<Int, String>, Int, String>?, settings: TreeMapSettings<String>): JPanel {
        val configuration = JPanel()
        configuration.layout = BoxLayout(configuration, BoxLayout.PAGE_AXIS)
        configuration.add(createGroupBy(Orientation.Vertical, model, settings))
        configuration.add(createSizeComboBox(model, settings))
        configuration.add(createColorComboBox(model, settings))
        configuration.add(createAlgorithmComboBox(settings.defaultColumnSettings))
        configuration.add(createRenderingComboBox(settings))
        configuration.add(Box.createGlue())
        return configuration
    }

    private fun createGroupBy(
        orientation: Orientation,
        model: TreeMapModel<AbstractTreeMapNode<Int, String>, Int, String>?,
        settings: TreeMapSettings<String>
    ): HierarchicalComboBox<String> {
        val groupBy: HierarchicalComboBox<String> =
            object : HierarchicalComboBox<String>(orientation, settings.groupByColumnsSelection.asProperty(), model!!.groupByColumns) {
                override fun getMaximumSize(): Dimension {
                    return super.getPreferredSize()
                }
            }
        groupBy.border = BorderFactory.createTitledBorder("Group by")
        groupBy.alignmentX = 0f
        return groupBy
    }

    /**
     * A component under a title. The border is set on a panel around the component rather than on the component: the
     * macOS look and feel ignores the border of a JComboBox, which then collapses under its title.
     */
    private fun titled(title: String, component: JComponent): JComponent {
        val panel = object : JPanel(BorderLayout()) {
            override fun getMaximumSize(): Dimension = Dimension(Int.MAX_VALUE, preferredSize.height)
        }
        panel.border = BorderFactory.createTitledBorder(title)
        panel.add(component)
        panel.alignmentX = 0f
        return panel
    }

    private fun createSizeComboBox(
        model: TreeMapModel<AbstractTreeMapNode<Int, String>, Int, String>?,
        settings: TreeMapSettings<String>
    ): JComponent {
        val sizeComboBox: JComboBox<String?> =
            object : JComboBox<String?>(SingleSelectionComboBoxModel(settings.sizeColumnSelection.asProperty(), model!!.sizeColumns)) {
                override fun getMaximumSize(): Dimension {
                    return super.getPreferredSize()
                }
            }
        return titled("Size", sizeComboBox)
    }

    private fun createColorComboBox(
        model: TreeMapModel<AbstractTreeMapNode<Int, String>, Int, String>?,
        settings: TreeMapSettings<String>
    ): JComponent {
        val sizeComboBox: JComboBox<String?> =
            object : JComboBox<String?>(SingleSelectionComboBoxModel(settings.colorColumnSelection.asProperty(), model!!.colorColumns)) {
                override fun getMaximumSize(): Dimension {
                    return super.getPreferredSize()
                }
            }
        return titled("Color", sizeComboBox)
    }

    private fun createAlgorithmComboBox(settings: TreeMapColumnSettings): JComponent {
        val algorithmComboBox: JComboBox<Algorithm> =
            object : JComboBox<Algorithm>(SingleSelectionComboBoxModel(settings.algorithmProperty,
                AlgorithmFactory.instance.entries)) {
                override fun getMaximumSize(): Dimension {
                    return super.getPreferredSize()
                }
            }
        return titled("Algorithm", algorithmComboBox)
    }

    private fun createRenderingComboBox(settings: TreeMapSettings<String>): JComponent {
        val renderingComboBox: JComboBox<Rendering?> =
            object : JComboBox<Rendering?>(SingleSelectionComboBoxModel(settings.renderingSelection.asProperty(), RenderingFactory.instance.entries)) {
                override fun getMaximumSize(): Dimension {
                    return super.getPreferredSize()
                }
            }
        return titled("Rendering", renderingComboBox)
    }
}
