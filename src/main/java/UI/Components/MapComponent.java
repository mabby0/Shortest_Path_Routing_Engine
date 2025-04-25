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
    private MapClickHandler clickHandler;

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
        });
    
        StackPane swingNodeContainer = new StackPane();
        swingNodeContainer.getChildren().add(swingNode);
    
        // Basic container setup
        swingNodeContainer.setPickOnBounds(true);
        swingNodeContainer.setMouseTransparent(false);
    
        // Remove all existing event filters and handlers
        this.clickHandler = new MapClickHandler(mapViewer, swingNodeContainer);
        bindContainerSize(swingNodeContainer);
    
        // Clear and set up new event handlers
        setupEventHandlers(swingNodeContainer);
    
        // Set up the map pane
        mapPane.setPickOnBounds(true);
        mapPane.getChildren().clear();
        mapPane.getChildren().add(swingNodeContainer);
        mapPane.setMinSize(400, 300);
        mapPane.setPrefSize(800, 600);
    }
    
    private void setupEventHandlers(StackPane container) {
    
        // Add debug handler
        container.addEventFilter(MouseEvent.ANY, event -> {
            System.err.println("Event: " + event.getEventType() + " at " + event.getX() + "," + event.getY());
        });
    
        // Add mouse pressed handler
        container.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
            System.err.println("Mouse pressed");
            dragHandler.handleMousePressed(event);
        });
    
        // Add mouse dragged handler
        container.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> {
            System.err.println("Mouse dragged");
            dragHandler.handleMouseDragged(event);
        });
    
        // Add mouse released handler
        container.addEventHandler(MouseEvent.MOUSE_RELEASED, event -> {
            System.err.println("Mouse released");
            dragHandler.handleMouseReleased(event);
        });
    
        // Add click handler
        container.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            System.err.println("Mouse clicked");
            if (!dragHandler.isDragging()) {
                clickHandler.handleClick(event);
            }
        });
    
        // Add zoom handler
        container.setOnScroll(event -> {
            System.err.println("Scroll event");
            zoomHandler.handleScroll(event);
        });
    }

    private void bindContainerSize(StackPane container) {
        container.prefWidthProperty().bind(mapPane.widthProperty());
        container.prefHeightProperty().bind(mapPane.heightProperty());
    }

    public Pane getMapPane() {
        return mapPane;
    }
}