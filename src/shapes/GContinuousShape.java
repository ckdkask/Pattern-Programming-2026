package shapes;

// 연속 입력(폴리곤, 자유곡선)으로 그려지는 도형 공통 인터페이스
public interface GContinuousShape {
    void setCurrentPoint(int x, int y);   // 미리보기 끝점 갱신
    void addPoint(int x, int y);          // 꼭짓점 추가
    void finish();                        // 입력 완료
    void setMoveStart(int x, int y);      // 이동 기준점 설정
}
