package UI.Components;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;

import javafx.embed.swing.SwingNode;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javax.swing.SwingUtilities;
import java.awt.geom.Point2D;


public class MapComponent {
    private static final double HELSINKI_LAT = 60.1699;
    private static final double HELSINKI_LON = 24.9384;
    private static final int MIN_ZOOM = 1;
    private static final int MAX_ZOOM = 15;
    private static final int DEFAULT_ZOOM = 5;

    private final Pane mapPane;
    private final JXMapViewer mapViewer;
    private Point2D dragStart;
    private boolean isDragging;

    public MapComponent(){
        this.mapPane = new Pane();
        this.mapViewer = createMapViewer();
        initializeMap();
    }

    private JXMapViewer createMapViewer() {
        JXMapViewer viewer = new JXMapViewer();
    
        OSMTileFactoryInfo info = new OSMTileFactoryInfo();
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setThreadPoolSize(8);
        viewer.setTileFactory(tileFactory);
        
        GeoPosition helsinki = new GeoPosition(HELSINKI_LAT, HELSINKI_LON);
        viewer.setZoom(DEFAULT_ZOOM);
        viewer.setAddressLocation(helsinki);
    
        return viewer;
    }
    private void initializeMap(){
        SwingNode swingNode = new SwingNode();

        SwingUtilities.invokeLater(() -> {
            swingNode.setContent(mapViewer);
        });

        javafx.scene.layout.StackPane swingNodeContainer = new javafx.scene.layout.StackPane(swingNode);
        swingNodeContainer.prefWidthProperty().bind(mapPane.widthProperty());
        swingNodeContainer.prefHeightProperty().bind(mapPane.heightProperty());
        
        swingNodeContainer.setOnMousePressed(this::handleMousePressed);
        swingNodeContainer.setOnMouseDragged(this::handleMouseDragged);
        swingNodeContainer.setOnMouseReleased(this::handleMouseReleased);
        swingNodeContainer.setOnScroll(this::handleScroll);
        

        mapPane.getChildren().add(swingNodeContainer);
    }

    private void handleScroll(ScrollEvent event){
        int currentZoom = mapViewer.getZoom();
        if(event.getDeltaY() > 0 && currentZoom > MIN_ZOOM){
            mapViewer.setZoom(currentZoom - 1);
        } else if (event.getDeltaY() < 0 && currentZoom < MAX_ZOOM){
            mapViewer.setZoom(currentZoom + 1);
        }
        event.consume();
    }
    
    private void handleMousePressed(MouseEvent event) {
        if (event.isSecondaryButtonDown()) {
            dragStart = new Point2D.Double(event.getX(), event.getY());
            isDragging = true;
            event.consume();
        }
    }

    private void handleMouseDragged(MouseEvent event){
        if (!isDragging || !event.isSecondaryButtonDown()) {
            return;
        }

        double dx = event.getX() - dragStart.getX();
        double dy = event.getY() - dragStart.getY();

        Point2D centerPoint = mapViewer.getTileFactory().geoToPixel(
            mapViewer.getCenterPosition(), 
            mapViewer.getZoom()
        );

        centerPoint.setLocation(
            centerPoint.getX() - dx,
            centerPoint.getY() - dy
        );

        GeoPosition newCenter = mapViewer.getTileFactory().pixelToGeo(
            centerPoint, 
            mapViewer.getZoom()
        );

        mapViewer.setAddressLocation(newCenter);
        
        dragStart = new Point2D.Double(event.getX(), event.getY());
        
        event.consume();
    }

    private void handleMouseReleased(MouseEvent event) {
        if (event.isSecondaryButtonDown()) {
            isDragging = false;
            dragStart = null;
            event.consume();
        }
    }

    public Pane getMapPane(){
        return mapPane;
    }
}
