package UI.Components;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.TileFactoryInfo;
import javafx.embed.swing.SwingNode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import javafx.scene.input.MouseEvent;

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
    

    SwingUtilities.invokeLater(() -> {
        swingNode.setContent(mapViewer);
        swingNode.setPickOnBounds(true);
        System.out.println("SwingNode initialized");
    });

    StackPane swingNodeContainer = new StackPane();
    swingNodeContainer.getChildren().add(swingNode);
    
    swingNodeContainer.setMouseTransparent(false);
    swingNodeContainer.setPickOnBounds(true);
    
    swingNode.setOnMousePressed(e -> {
        System.out.println("SwingNode pressed at: " + e.getSceneX() + ", " + e.getSceneY());
        e.consume();
    });

    swingNodeContainer.setOnMousePressed(e -> {
        System.out.println("Container pressed at: " + e.getSceneX() + ", " + e.getSceneY());
        dragHandler.handleMousePressed(e);
        e.consume();
    });

    bindContainerSize(swingNodeContainer);
    setupEventHandlers(swingNodeContainer);

    mapPane.setPickOnBounds(true);
    mapPane.setMouseTransparent(false);
    mapPane.getChildren().clear();
    mapPane.getChildren().add(swingNodeContainer);

    mapPane.setMinSize(400, 300);
    mapPane.setPrefSize(800, 600);

    mapPane.setOnMousePressed(e -> {
        System.out.println("MapPane pressed at: " + e.getSceneX() + ", " + e.getSceneY());
        e.consume();
    });
    }


    private void bindContainerSize(StackPane container) {
        container.prefWidthProperty().bind(mapPane.widthProperty());
        container.prefHeightProperty().bind(mapPane.heightProperty());
    }

    private void setupEventHandlers(StackPane container) {
        container.addEventHandler(MouseEvent.ANY, e -> {
            System.out.println("Event type: " + e.getEventType());
        });
    
        container.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            System.out.println("Container pressed - handler");
            dragHandler.handleMousePressed(e);
        });
    
        container.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            System.out.println("Container dragged - handler");
            dragHandler.handleMouseDragged(e);
        });
    
        container.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            System.out.println("Container released - handler");
            dragHandler.handleMouseReleased(e);
        });
    
        container.setOnScroll(zoomHandler::handleScroll);
    }

    public Pane getMapPane() {
        return mapPane;
    }
}