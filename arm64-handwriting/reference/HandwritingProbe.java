package sc.common.lib;

import android.app.Instrumentation;
import android.os.Bundle;

/** Runs in the installed target APK's process and uses its JNI methods. */
public final class HandwritingProbe extends Instrumentation {
    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        result.putString("stream", "\n" + HandwritingVectors.run());
        finish(-1, result);
    }
}
