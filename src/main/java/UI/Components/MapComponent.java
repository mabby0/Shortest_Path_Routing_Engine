package UI.Components;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
import javafx.embed.swing.SwingNode;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import javafx.scene.input.MouseEvent;

import javax.swing.SwingUtilities;
import javax.swing.event.MouseInputListener;

import UI.Components.Helper.PixelToCoordinate;
import UI.Config.MapConfig;

public class MapComponent {
    private final Pane mapPane;
    private final JXMapViewer mapViewer;
    private final MapConfig config;
    private final MapZoomHandler zoomHandler;

    public MapComponent() {
        this.config = new MapConfig();
        this.mapPane = new Pane();
        this.mapViewer = createMapViewer();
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
        bindContainerSize(swingNodeContainer);
    
        // Clear and set up new event handlers
        setupEventHandlers(swingNodeContainer);
        
        setupDragFunctionality(mapViewer);

        // Set up the map pane
        mapPane.setPickOnBounds(true);
        mapPane.getChildren().clear();
        mapPane.getChildren().add(swingNodeContainer);
        mapPane.setMinSize(400, 300);
        mapPane.setPrefSize(800, 600);


        PixelToCoordinate converter = new PixelToCoordinate(mapViewer);
        swingNode.setOnMouseClicked(evt -> {
        Point2D fxPt = new Point2D(evt.getX(), evt.getY());
        GeoPosition geo = converter.pixelToGeo(fxPt);
        System.out.println("clicked on geo-coord: " + geo.getLatitude()
                           + " / " + geo.getLongitude());
    });
    }
    
    private void setupDragFunctionality(JXMapViewer mapViewer){
        MouseInputListener mia = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(mia);
        mapViewer.addMouseMotionListener(mia);

    }

    private void setupEventHandlers(StackPane container) {
        container.addEventFilter(MouseEvent.ANY, event -> {
            System.err.println("Event: " + event.getEventType() + " at " + event.getX() + "," + event.getY());
        });
        // Scroll handler for zooming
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