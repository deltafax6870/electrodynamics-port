package electrodynamics.client.render;
import voltaic.client.render.nativebridge.NativeRenderBuffers;
/** Only extraction reads mutable world state; submission consumes the frozen native geometry. */
public final class NativeLevelGeometry {
 private static final ThreadLocal<NativeRenderBuffers> CURRENT=new ThreadLocal<>();
 private NativeLevelGeometry(){}
 public static void begin(NativeRenderBuffers capture){if(CURRENT.get()!=null)throw new IllegalStateException("Nested level capture");CURRENT.set(capture);}
 public static NativeRenderBuffers current(){var result=CURRENT.get();if(result==null)throw new IllegalStateException("World geometry requires extraction");return result;}
 public static void end(){CURRENT.remove();}
}
