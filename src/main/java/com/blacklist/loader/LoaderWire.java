/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.stream.JsonReader
 *  com.google.gson.stream.JsonToken
 */
package com.blacklist.loader;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.blacklist.updater.StrictJson;
import com.blacklist.loader.FeatureGroup;
import com.blacklist.loader.FeatureManifest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class LoaderWire {
    private static final int l = 4096;
    private static final int G = 699052;
    private static final int M = 703404;
    private static final int a = 1280329521;
    private static final String A = "/api/client/loader/v1/";
    private static final Duration b = Duration.ofSeconds(20L);
    private static final HttpClient L = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).followRedirects(HttpClient.Redirect.NEVER).build();
    private static final SecureRandom j = new SecureRandom();
    private final URI Q;
    private final Map<String, PublicKey> n;

    public LoaderWire(URI uRI, Map<String, PublicKey> map) {
        boolean bl;
        String string = uRI.getHost();
        boolean bl2 = bl = string != null && List.of("127.0.0.1", "localhost", "[::1]").contains(string);
        if (!(string != null && uRI.getUserInfo() == null && uRI.getQuery() == null && uRI.getFragment() == null && (uRI.getPath().isEmpty() || uRI.getPath().equals("/")) && ("https".equals(uRI.getScheme()) || bl && "http".equals(uRI.getScheme())))) {
            throw new IllegalArgumentException("Feature downloads require HTTPS");
        }
        this.Q = uRI;
        this.n = Map.copyOf(map);
    }

    /*
     * Exception decompiling
     */
    public FeatureGroup fetch(FeatureManifest.Identity var1_1, PublicKey var2_2, ClassLoader var3_3, Install var4_4, String var5_5) throws IOException, InterruptedException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Started 2 blocks at once
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.getStartingBlocks(Op04StructuredStatement.java:412)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:487)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private static Map<String, String> n(byte[] byArray) throws IOException {
        HashMap<String, String> hashMap = new HashMap<String, String>(3);
        try (JsonReader jsonReader = new JsonReader((Reader)new StringReader(new String(byArray, StandardCharsets.UTF_8)));){
            jsonReader.setLenient(false);
            jsonReader.beginObject();
            while (jsonReader.hasNext()) {
                String string;
                int n = switch (string = jsonReader.nextName()) {
                    case "proof" -> 4096;
                    case "manifest" -> 699052;
                    case "signature" -> 86;
                    default -> throw new IOException("Unexpected feature manifest response field");
                };
                if (hashMap.containsKey(string) || jsonReader.peek() != JsonToken.STRING) {
                    throw new IOException("Invalid feature manifest response field");
                }
                String string2 = jsonReader.nextString();
                if (string2.length() > n) {
                    throw new IOException("Feature manifest response field exceeds its size limit");
                }
                hashMap.put(string, string2);
            }
            jsonReader.endObject();
            if (hashMap.size() != 3 || jsonReader.peek() != JsonToken.END_DOCUMENT) {
                throw new IOException("Incomplete feature manifest response");
            }
        }
        catch (IllegalStateException illegalStateException) {
            throw new IOException("Invalid feature manifest response", illegalStateException);
        }
        return hashMap;
    }

    private static Request W(Install install, FeatureManifest.Identity identity, String string, String string2, String string3) throws IOException {
        String string4;
        byte[] byArray = new byte[32];
        j.nextBytes(byArray);
        String string5 = HexFormat.of().formatHex(byArray);
        long l = Instant.now().getEpochSecond();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("token", install.token());
        jsonObject.addProperty("grant", install.grant());
        jsonObject.addProperty("deviceKey", install.deviceKey());
        jsonObject.addProperty("challenge", string5);
        jsonObject.addProperty("timestamp", (Number)l);
        jsonObject.addProperty("release", identity.release());
        jsonObject.addProperty("artifactSha256", identity.artifactSha256());
        jsonObject.addProperty("manifestSha256", string2);
        jsonObject.addProperty("groupId", string3);
        String string6 = string4 = install.sessionProof() == null ? "" : install.sessionProof().create();
        if (string4 == null || string4.length() > 2048) {
            throw new IOException("Invalid account session proof");
        }
        jsonObject.addProperty("sessionProof", string4);
        String string7 = String.join((CharSequence)"\n", "blacklist-loader-request-v1", string, LoaderWire.y(install.token().getBytes(StandardCharsets.UTF_8)), LoaderWire.y(install.grant().getBytes(StandardCharsets.UTF_8)), install.deviceKey(), string5, Long.toString(l), identity.release(), identity.artifactSha256(), string2, string3, LoaderWire.y(string4.getBytes(StandardCharsets.UTF_8)));
        jsonObject.addProperty("deviceSignature", install.signer().sign(string7));
        return new Request(jsonObject, string, string5, string3);
    }

    private void k(String string, Install install, FeatureManifest.Identity identity, Request request, String string2, String string3) throws IOException {
        Signature signature;
        String[] stringArray = string.split("\\.", -1);
        if (stringArray.length != 3 || !stringArray[0].matches("[A-Za-z0-9_-]{1,32}")) {
            throw new IOException("Invalid feature download proof");
        }
        PublicKey publicKey = this.n.get(stringArray[0]);
        if (publicKey == null) {
            throw new IOException("Untrusted feature download issuer");
        }
        try {
            signature = Signature.getInstance("Ed25519");
            signature.initVerify(publicKey);
            signature.update((stringArray[0] + "." + stringArray[1]).getBytes(StandardCharsets.US_ASCII));
            if (!signature.verify(LoaderWire.S(stringArray[2], 64))) {
                throw new IOException("Feature download signature rejected");
            }
        }
        catch (GeneralSecurityException generalSecurityException) {
            throw new IOException("Feature download proof verification failed", generalSecurityException);
        }
        signature = StrictJson.object(LoaderWire.S(stringArray[1], 4096));
        StrictJson.fields((JsonObject)signature, "iss", "aud", "sub", "device", "challenge", "operation", "release", "artifactSha256", "manifestSha256", "groupId", "keySha256", "iat", "exp");
        long l = Instant.now().getEpochSecond();
        long l2 = StrictJson.number((JsonObject)signature, "iat", Math.max(1L, l - 60L), l + 30L);
        long l3 = StrictJson.number((JsonObject)signature, "exp", l + 1L, l2 + 60L);
        if (!(l3 > l2 && LoaderWire.x((JsonObject)signature, "iss", "https://blacklistclient.invalid") && LoaderWire.x((JsonObject)signature, "aud", "blacklist-loader-v1") && LoaderWire.x((JsonObject)signature, "sub", install.subject()) && LoaderWire.x((JsonObject)signature, "device", install.fingerprint()) && LoaderWire.x((JsonObject)signature, "operation", request.operation()) && LoaderWire.x((JsonObject)signature, "challenge", request.challenge()) && LoaderWire.x((JsonObject)signature, "release", identity.release()) && LoaderWire.x((JsonObject)signature, "artifactSha256", identity.artifactSha256()) && LoaderWire.x((JsonObject)signature, "manifestSha256", string2) && LoaderWire.x((JsonObject)signature, "groupId", request.groupId()) && LoaderWire.x((JsonObject)signature, "keySha256", string3))) {
            throw new IOException("Feature download proof does not match the authorized request");
        }
    }

    private byte[] J(Request request, int n, String string) throws IOException, InterruptedException {
        HttpRequest httpRequest = HttpRequest.newBuilder(this.Q.resolve(A + request.operation())).timeout(b).header("Content-Type", "application/json").header("Accept", string).POST(HttpRequest.BodyPublishers.ofString(request.body().toString())).build();
        CompletableFuture completableFuture = L.sendAsync(httpRequest, responseInfo -> {
            boolean bl = responseInfo.statusCode() == 200 && responseInfo.headers().firstValue("Content-Type").map(string2 -> string2.split(";", 2)[0].strip().equalsIgnoreCase(string)).orElse(false) != false;
            return new LimitedBody(bl ? n : 8192);
        });
        try {
            HttpResponse httpResponse = completableFuture.get(b.toMillis(), TimeUnit.MILLISECONDS);
            if (httpResponse.statusCode() != 200) {
                throw new IOException("Feature download request refused (HTTP " + httpResponse.statusCode() + ")");
            }
            if (!httpResponse.headers().firstValue("Content-Type").map(string2 -> string2.split(";", 2)[0].strip().equalsIgnoreCase(string)).orElse(false).booleanValue()) {
                throw new IOException("Invalid feature download response media type");
            }
            return (byte[])httpResponse.body();
        }
        catch (InterruptedException interruptedException) {
            completableFuture.cancel(true);
            throw interruptedException;
        }
        catch (TimeoutException timeoutException) {
            completableFuture.cancel(true);
            throw new IOException("Feature download timed out", timeoutException);
        }
        catch (ExecutionException executionException) {
            Throwable throwable = executionException.getCause();
            if (throwable instanceof IOException) {
                IOException iOException = (IOException)throwable;
                throw iOException;
            }
            throw new IOException("Feature download request failed", executionException.getCause());
        }
    }

    private static boolean x(JsonObject jsonObject, String string, String string2) throws IOException {
        return StrictJson.string(jsonObject, string, 128).equals(string2);
    }

    private static byte[] S(String string, int n) throws IOException {
        try {
            byte[] byArray = Base64.getUrlDecoder().decode(string);
            if (byArray.length == 0 || byArray.length > n || !Base64.getUrlEncoder().withoutPadding().encodeToString(byArray).equals(string)) {
                throw new IOException("Invalid base64url field in the feature download response");
            }
            return byArray;
        }
        catch (IllegalArgumentException illegalArgumentException) {
            throw new IOException("Invalid base64url field in the feature download response", illegalArgumentException);
        }
    }

    private static String y(byte[] byArray) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(byArray));
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("JVM is missing SHA-256", noSuchAlgorithmException);
        }
    }

    public record Install(String token, String grant, String deviceKey, String fingerprint, String subject, ProofSigner signer, SessionProof sessionProof) {
        public Install(String string, String string2, String string3, String string4, String string5, ProofSigner proofSigner) {
            this(string, string2, string3, string4, string5, proofSigner, null);
        }

        @Override
        public String toString() {
            return "Loader install credential";
        }
    }

    private record Request(JsonObject body, String operation, String challenge, String groupId) {
        @Override
        public String toString() {
            return "Feature " + this.operation + " request";
        }
    }

    @FunctionalInterface
    public static interface SessionProof {
        public String create() throws IOException;
    }

    @FunctionalInterface
    public static interface ProofSigner {
        public String sign(String var1) throws IOException;
    }

    private static final class LimitedBody
    implements HttpResponse.BodySubscriber<byte[]> {
        private final CompletableFuture<byte[]> J = new CompletableFuture();
        private final ByteArrayOutputStream j = new ByteArrayOutputStream();
        private final int M;
        private Flow.Subscription B;

        LimitedBody(int n) {
            this.M = n;
        }

        @Override
        public CompletionStage<byte[]> getBody() {
            return this.J;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.B = subscription;
            subscription.request(1L);
        }

        @Override
        public void onNext(List<ByteBuffer> list) {
            for (ByteBuffer byteBuffer : list) {
                if (byteBuffer.remaining() > this.M - this.j.size()) {
                    this.B.cancel();
                    this.J.completeExceptionally(new IOException("Feature download response exceeds its size limit"));
                    return;
                }
                byte[] byArray = new byte[byteBuffer.remaining()];
                byteBuffer.get(byArray);
                this.j.writeBytes(byArray);
            }
            this.B.request(1L);
        }

        @Override
        public void onError(Throwable throwable) {
            this.J.completeExceptionally(throwable);
        }

        @Override
        public void onComplete() {
            this.J.complete(this.j.toByteArray());
        }
    }
}

