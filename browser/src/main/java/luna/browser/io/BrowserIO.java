package luna.browser.io;

import java.io.IOException;
import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/**
 * Bridges asynchronous browser asset and binary WebSocket operations to shared Java streams.
 *
 * @author lare96
 */
public final class BrowserIO {

    private BrowserIO() {
    }

    @Async
    public static native byte[] fetchBytes(String url) throws IOException;

    private static void fetchBytes(String url, AsyncCallback<byte[]> callback) {
        fetch(url, null, (data, error) -> completeBytes(data, error, callback));
    }

    @Async
    public static native byte[] fetchCheckedBytes(String url, String sha256) throws IOException;

    private static void fetchCheckedBytes(String url, String sha256, AsyncCallback<byte[]> callback) {
        fetch(url, sha256, (data, error) -> completeBytes(data, error, callback));
    }

    private static void completeBytes(JSObject data, String error, AsyncCallback<byte[]> callback) {
        if (error != null) {
            callback.error(new IOException(error));
            return;
        }
        if (data == null) {
            callback.complete(null);
            return;
        }
        int length = length(data);
        byte[] bytes = new byte[length];
        for (int index = 0; index < length; index++) bytes[index] = (byte) at(data, index);
        callback.complete(bytes);
    }

    @JSBody(params = {"url", "sha256", "callback"}, script = "window.LunaAssetStore.fetch(url, sha256, callback);")
    private static native void fetch(String url, String sha256, Completion callback);

    @JSBody(params = "data", script = "return data.length;")
    private static native int length(JSObject data);

    @JSBody(params = {"data", "index"}, script = "return data[index];")
    private static native int at(JSObject data, int index);

    @Async
    public static native JSObject openSocket(String host, int port) throws IOException;

    private static void openSocket(String host, int port, AsyncCallback<JSObject> callback) {
        connect(host, port, (state, error) -> {
            if (error != null) callback.error(new IOException(error));
            else callback.complete(state);
        });
    }

    @JSBody(params = {"host", "port", "callback"}, script = """
            var config = window.LUNA_CLIENT_CONFIG;
            if (!config || typeof config.websocketUrl !== 'string') {
                callback(null, 'Browser networking gateway is not configured for ' + host + ':' + port);
                return;
            }
            try {
                if (host !== config.host || port !== config.port) {
                    callback(null, 'Browser connection does not match the selected client.properties');
                    return;
                }
                var endpoint = config.websocketUrl === 'same-origin'
                    ? location.origin.replace(/^http/, 'ws') + '/game' : config.websocketUrl;
                var url = new URL(endpoint, location.href);
                var socket = new WebSocket(url);
                socket.binaryType = 'arraybuffer';
                var state = {socket: socket, queue: [], offset: 0, queuedBytes: 0, closed: false,
                    disposed: false, failure: null, waiting: [], receivedBytes: 0, sentBytes: 0};
                var finish = function(error) {
                    if (!callback) return;
                    var deliver = callback;
                    callback = null;
                    clearTimeout(timer);
                    deliver(error ? null : state, error);
                };
                var notify = function() {
                    var waiting = state.waiting.splice(0);
                    waiting.forEach(function(waiter) { waiter(); });
                };
                var detach = function() {
                    socket.onopen = socket.onmessage = socket.onerror = socket.onclose = null;
                    window.removeEventListener('pagehide', onPageHide);
                    if (window._lunaSocket === state) window._lunaSocket = null;
                };
                var onPageHide = function() { state.dispose(); };
                state.dispose = function(error, code, reason) {
                    if (state.disposed) return;
                    state.disposed = true;
                    state.closed = true;
                    state.failure = error || null;
                    state.queue.length = state.offset = state.queuedBytes = 0;
                    detach();
                    try {
                        if (code === undefined) socket.close();
                        else socket.close(code, reason);
                    } finally {
                        try {
                            finish(error || 'Browser game socket closed');
                        } finally {
                            notify();
                        }
                    }
                };
                var timer = setTimeout(function() {
                    state.dispose('Browser gateway connection timed out');
                }, 30000);
                socket.onopen = function() { finish(null); };
                socket.onmessage = function(event) {
                    var size = event.data.byteLength;
                    if (state.closed || !size) return;
                    if (state.queuedBytes + size > 8 * 1024 * 1024) {
                        state.dispose('Browser socket receive queue is full', 4009, 'Game receive queue exceeded its limit');
                        return;
                    }
                    state.receivedBytes += size;
                    state.queuedBytes += size;
                    state.queue.push(new Int8Array(event.data));
                    notify();
                };
                socket.onerror = function() {
                    if (callback) state.dispose('Unable to connect to browser networking gateway');
                };
                socket.onclose = function(event) {
                    // Keep received bytes so the client can read the peer's final reply before EOF.
                    state.closed = true;
                    detach();
                    try {
                        finish('Browser networking gateway closed (' + event.code + ')');
                    } finally {
                        notify();
                    }
                };
                window._lunaSocket = state;
                window.addEventListener('pagehide', onPageHide);
            } catch (error) {
                callback(null, String(error));
            }
            """)
    private static native void connect(String host, int port, Completion callback);

    @Async
    public static native byte[] readSocket(JSObject state, int length, int timeout) throws IOException;

    private static void readSocket(JSObject state, int length, int timeout, AsyncCallback<byte[]> callback) {
        receive(state, length, timeout, (data, error) -> completeBytes(data, error, callback));
    }

    @JSBody(params = {"state", "length", "timeout", "callback"}, script = """
            var finished = false;
            var timer = null;
            var finish = function(data, error) {
                if (finished) return;
                finished = true;
                if (timer !== null) clearTimeout(timer);
                var index = state.waiting.indexOf(poll);
                if (index >= 0) state.waiting.splice(index, 1);
                callback(data, error);
            };
            var poll = function() {
                if (state.queue.length) {
                    var first = state.queue[0];
                    var count = Math.min(length, first.length - state.offset);
                    var data = first.subarray(state.offset, state.offset + count);
                    state.offset += count;
                    state.queuedBytes -= count;
                    if (state.offset === first.length) {
                        state.queue.shift();
                        state.offset = 0;
                    }
                    finish(data, null);
                } else if (state.closed) finish(null, state.failure);
                else state.waiting.push(poll);
            };
            if (timeout > 0) timer = setTimeout(function() {
                finish(null, 'Browser socket read timed out');
            }, timeout);
            poll();
            """)
    private static native void receive(JSObject state, int length, int timeout, Completion callback);

    @JSBody(params = "state", script = """
            return state.queuedBytes || (state.closed ? -1 : 0);
            """)
    public static native int available(JSObject state);

    public static void writeSocket(JSObject state, byte[] bytes, int offset, int length) throws IOException {
        JSObject data = allocate(length);
        for (int index = 0; index < length; index++) put(data, index, bytes[offset + index]);
        String error = send(state, data);
        if (error != null) throw new IOException(error);
    }

    @JSBody(params = "length", script = "return new Int8Array(length);")
    private static native JSObject allocate(int length);

    @JSBody(params = {"data", "index", "value"}, script = "data[index] = value;")
    private static native void put(JSObject data, int index, int value);

    @JSBody(params = {"state", "data"}, script = """
            try {
                if (state.closed || state.socket.readyState !== WebSocket.OPEN) return 'Browser socket is closed';
                if (state.socket.bufferedAmount + data.length > 1024 * 1024) {
                    state.dispose('Browser socket send queue is full', 4009, 'Game send queue exceeded its limit');
                    return 'Browser socket send queue is full';
                }
                state.socket.send(data);
                state.sentBytes += data.length;
                return null;
            } catch (error) { return String(error); }
            """)
    private static native String send(JSObject state, JSObject data);

    @JSBody(params = "state", script = "state.dispose();")
    public static native void close(JSObject state);

    /**
     * Releases the current transport when the browser game loop exits.
     */
    @JSBody(script = "var state = window._lunaSocket; if (state) state.dispose();")
    public static native void closeCurrentSocket();

    @JSBody(script = """
            try {
                var value = Number(localStorage.getItem('luna.teavm.uid'));
                if (!Number.isInteger(value) || value <= 0 || value > 99999999) {
                    value = 1 + Math.floor(Math.random() * 99999999);
                    localStorage.setItem('luna.teavm.uid', String(value));
                }
                return value;
            } catch (error) { return 1 + Math.floor(Math.random() * 99999999); }
            """)
    public static native int deviceId();

    /**
     * Receives browser data or a concrete browser failure.
     *
     * @author lare96
     */
    @JSFunctor
    private interface Completion extends JSObject {
        void complete(JSObject data, String error);
    }
}
