package com.example.fitbase;
//Importing all the necessary imports here
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.*;

public class Ai_chatbot extends AppCompatActivity {
    //declaring all the global variables and UI/UX elements here
    private EditText Message_Input;
    private ImageButton Send_button;
    private RecyclerView chatRecyclerView;
    private TextView welcomeMessage;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatHistory;

    //this here is the api key for Deepseek's Ai
    private static final String API_KEY = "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";
    //this is the URL the API key will communicate through
    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";
    //this is the model of deepseek used for the AI chatbot
    private static final String MODEL = "deepseek/deepseek-chat-v3-0324:free";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chatbot);
        //initializing all the UI/UX elements here
        Message_Input = findViewById(R.id.MessageEditText);
        Send_button = findViewById(R.id.SendButton);
        chatRecyclerView = findViewById(R.id.RecyclerView);
        welcomeMessage = findViewById(R.id.WelcomeText);
        //Calling all the methods to run the chatbot
        Set_up_recyclerView();
        Set_up_SendButton();
    }

    //setting up the recycler view for the chatbot response
    private void Set_up_recyclerView() {
        chatHistory = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatHistory);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);
    }

    //setting up the send button for the chatbot Assistant
    private void Set_up_SendButton() {
        Send_button.setOnClickListener(v -> {
            String userMessage = Message_Input.getText().toString().trim();
            if (!userMessage.isEmpty()) {
                Adding_Message(userMessage, true);
                Message_Input.setText("");
                welcomeMessage.setVisibility(View.GONE);
                fetchBotResponse(userMessage);
            }
        });
    }

    //adding the User and Chatbot messages to the recycler view
    private void Adding_Message(String message, boolean isUser) {
        chatHistory.add(new ChatMessage(message, isUser));
        chatAdapter.notifyItemInserted(chatHistory.size() - 1);
        chatRecyclerView.scrollToPosition(chatHistory.size() - 1);
    }

    //fetching the response from the API(Deepseek's API)
    private void fetchBotResponse(String userPrompt) {
        OkHttpClient client = new OkHttpClient();//creating a new client for the API

        //Using try Catch statements for efficient error handling
        try {
            // Construct messages array
            JSONArray messages = new JSONArray();//creating a new array for the messages
            //adding the user prompt to the messages array
            messages.put(new JSONObject()
                    .put("role", "user")
                    .put("content", userPrompt));

            // Construct request body
            JSONObject requestBodyJson = new JSONObject();//creating a new object for the request body
            requestBodyJson.put("model", MODEL);//setting the model
            requestBodyJson.put("messages", messages);//setting the messages

            // Convert request body to JSON string
            RequestBody requestBody = RequestBody.create(
                    requestBodyJson.toString(),
                    MediaType.get("application/json")
            );

            // Build request
            Request request = new Request.Builder()
                    .url(API_URL)//setting the url, from where i got the API key from
                    .addHeader("Authorization", "Bearer " + API_KEY)//setting the API key
                    .addHeader("Content-Type", "application/json")
                    .addHeader("HTTP-Referer", "https://fitbase.app")
                    .addHeader("X-Title", "FitBase AI Chat")
                    .post(requestBody)
                    .build();

            // Send request asynchronously
            client.newCall(request).enqueue(new Callback() {
                @Override
                //this method is called when the request fails, it displays the error message and the error code
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Adding_Message("Error: " + e.getMessage(), false));
                }

                @Override
                //this method is called when the request is successful, it displays the response to the user
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        runOnUiThread(() -> Adding_Message("Error: " + response.code() + " - Unable to fetch response.", false));
                        return;
                    }

                    // Parse response body
                    try {
                        String responseBody = response.body().string();
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        String botReply = jsonResponse.getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content");

                        runOnUiThread(() -> Adding_Message(botReply.trim(), false));
                    }
                    //Catches the parsing error and displays it to the user
                    catch (Exception e) {
                        runOnUiThread(() -> Adding_Message("Parsing error: " + e.getMessage(), false));
                    }
                }
            });

        }
        //Catches the exception and displays it to the user
        catch (Exception e) {
            runOnUiThread(() -> Adding_Message("Unexpected error: " + e.getMessage(), false));
        }
    }
}
