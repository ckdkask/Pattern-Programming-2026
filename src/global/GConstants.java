package global;

import shapes.*;

public class GConstants {

    // attribute
    public enum EDrawingType {
        e2Point, eNPoint
    }

    public enum EShapeType {
        eSelect   ("선택",     new GRectangle(), EDrawingType.e2Point),
        eRectangle("네모",     new GRectangle(), EDrawingType.e2Point),
        eOval     ("동그라미", new GOval(),       EDrawingType.e2Point),
        eLine     ("라인",     new GLine(),       EDrawingType.e2Point),
        ePolygon  ("폴리곤",   new GPolygon(),    EDrawingType.eNPoint),
        ePath     ("자유곡선", new GPath(),        EDrawingType.eNPoint),
        eText     ("텍스트",   new GText(),        EDrawingType.e2Point);

        // attribute
        private final String       name;
        private final GShape       shape;
        private final EDrawingType drawingType;

        // constructor
        EShapeType(String name, GShape shape, EDrawingType drawingType) {
            this.name        = name;
            this.shape       = shape;
            this.drawingType = drawingType;
        }

        // getter
        public String       getName()       { return this.name; }
        public EDrawingType getDrawingType(){ return this.drawingType; }
        public GShape       getShape()      { return this.shape.clone(); }
    }
}
