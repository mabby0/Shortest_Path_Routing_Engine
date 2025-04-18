package UI.Components;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.TileFactoryInfo;
import javafx.embed.swing.SwingNode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javax.swing.SwingUtilities;

import UI.Config.MapConfig;

public class MapComponent {
    private final Pane mapPane;
    private final JXMapViewer mapViewer;
    private final MapConfig config;
    private final MapDragHandler dragHandler;
    private final MapZoomHandler zoomHandler;

    public MapComponent() {
        this.config = new MapConfig();
        this.mapPane = new Pane();
        this.mapViewer = createMapViewer();
        this.dragHandler = new MapDragHandler(mapViewer);
        this.zoomHandler = new MapZoomHandler(mapViewer, config);
        initializeMap();
    }

    private JXMapViewer createMapViewer() {
        JXMapViewer viewer = new JXMapViewer();
        configureTileFactory(viewer);
        viewer.setZoom(config.getDefaultZoom());
        viewer.setAddressLocation(config.getDefaultCenter());
        return viewer;
    }

    private void configureTileFactory(JXMapViewer viewer) {
        TileFactoryInfo info = new OSMTileFactoryInfo();
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setThreadPoolSize(config.getThreadPoolSize());
        viewer.setTileFactory(tileFactory);
    }

    private void initializeMap() {
        SwingNode swingNode = new SwingNode();
        SwingUtilities.invokeLater(() -> swingNode.setContent(mapViewer));

        StackPane swingNodeContainer = new StackPane(swingNode);
        bindContainerSize(swingNodeContainer);
        setupEventHandlers(swingNodeContainer);
        
        mapPane.getChildren().add(swingNodeContainer);
    }

    private void bindContainerSize(StackPane container) {
        container.prefWidthProperty().bind(mapPane.widthProperty());
        container.prefHeightProperty().bind(mapPane.heightProperty());
    }

    private void setupEventHandlers(StackPane container) {
        container.setOnMousePressed(dragHandler::handleMousePressed);
        container.setOnMouseDragged(dragHandler::handleMouseDragged);
        container.setOnMouseReleased(dragHandler::handleMouseReleased);
        container.setOnScroll(zoomHandler::handleScroll);
    }

    public Pane getMapPane() {
        return mapPane;
    }
}