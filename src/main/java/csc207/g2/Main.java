package csc207.g2;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.internal.GsonBuildConfig;
import csc207.g2.entities.Configuration;
import lombok.SneakyThrows;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    @SneakyThrows
    static void main() {

        Configuration config; // config var
        String rawJson = Files.readString(Path.of("settings.json"));
        config = new Gson().fromJson(rawJson, Configuration.class);

        System.out.println(config.getApiKey());
        System.out.println(config.getCanvasDomain());


        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(config.getCanvasDomain() + "/api/v1/courses")
                .addHeader("Authorization", "Bearer " + config.getApiKey())
                .build();

        Call call = client.newCall(request);
        Response response = call.execute();
        System.out.println(response.body().string());


    }
}
