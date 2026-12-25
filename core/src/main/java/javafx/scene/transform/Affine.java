package javafx.scene.transform;

import jfx2web.Matrix;

import javafx.beans.property.DoubleProperty;

/** Any 2D affine transform: x' = mxx x + mxy y + tx, y' = myx x + myy y + ty (the third dimension is not there). */
public class Affine extends Transform {
    final DoubleProperty mxx = web_number("mxx", 1), mxy = web_number("mxy", 0), tx = web_number("tx", 0);
    final DoubleProperty myx = web_number("myx", 0), myy = web_number("myy", 1), ty = web_number("ty", 0);

    public Affine() { }

    public Affine(double mxx, double mxy, double tx, double myx, double myy, double ty) {
        setMxx(mxx);
        setMxy(mxy);
        setTx(tx);
        setMyx(myx);
        setMyy(myy);
        setTy(ty);
    }

    @Override public Matrix web_matrix() { return new Matrix(getMxx(), getMyx(), getMxy(), getMyy(), getTx(), getTy()); }

    public final DoubleProperty mxxProperty() { return mxx; }
    public final double getMxx() { return mxx.get(); }
    public final void setMxx(double v) { mxx.set(v); }
    public final DoubleProperty mxyProperty() { return mxy; }
    public final double getMxy() { return mxy.get(); }
    public final void setMxy(double v) { mxy.set(v); }
    public final DoubleProperty txProperty() { return tx; }
    public final double getTx() { return tx.get(); }
    public final void setTx(double v) { tx.set(v); }
    public final DoubleProperty myxProperty() { return myx; }
    public final double getMyx() { return myx.get(); }
    public final void setMyx(double v) { myx.set(v); }
    public final DoubleProperty myyProperty() { return myy; }
    public final double getMyy() { return myy.get(); }
    public final void setMyy(double v) { myy.set(v); }
    public final DoubleProperty tyProperty() { return ty; }
    public final double getTy() { return ty.get(); }
    public final void setTy(double v) { ty.set(v); }
}
