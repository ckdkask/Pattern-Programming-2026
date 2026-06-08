package transformer;

import shapes.GShape;

abstract public class GTransformer {

    // association
    protected GShape shape;

    // constructor
    public GTransformer(GShape shape) {
        this.shape = shape;
    }

    // methods
    abstract public void start(int x, int y);   // 변환 시작 (마우스 누름)
    abstract public void keep(int x, int y);     // 변환 진행 (드래그/이동)
    abstract public void finish(int x, int y);   // 변환 완료 (마우스 뗌)
    public void cont(int x, int y) {}            // 연속 입력 (폴리곤 꼭짓점 추가)
}
