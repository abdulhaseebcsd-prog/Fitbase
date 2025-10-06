package com.example.fitbase;
//Importing all the necessary libraries
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {
    //declaring all the UI/UX elements
    private List<ChatMessage> chatMessages;

    //this is the constructor for the ChatAdapter
    public ChatAdapter(List<ChatMessage> chatMessages) {
        this.chatMessages = chatMessages;
    }

    @NonNull
    @Override
    //creating the view holder for the ChatAdapter
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_item, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    //binding the view holder for the ChatAdapter
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage msg = chatMessages.get(position);
        //checking if the message is from the user or not
        if (msg.isUser()) {
            holder.rightView.setVisibility(View.VISIBLE);
            holder.leftView.setVisibility(View.GONE);
            holder.rightText.setText(msg.getMessage());
        }
        //checking if the message is from the AI chatbot
        else {
            holder.leftView.setVisibility(View.VISIBLE);
            holder.rightView.setVisibility(View.GONE);
            holder.leftText.setText(msg.getMessage());
        }
    }

    @Override
    //getting the item count for the ChatAdapter
    public int getItemCount() {
        return chatMessages.size();
    }

    //creating the view holder for the ChatAdapter
    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        //declaring all the UI/UX elements
        LinearLayout leftView, rightView;
        TextView leftText, rightText;

        //this is the constructor for the ChatViewHolder
        public ChatViewHolder(@NonNull View itemView) {
            //initializing all the UI/UX elements
            super(itemView);
            leftView = itemView.findViewById(R.id.LeftChatView);
            rightView = itemView.findViewById(R.id.RightChatView);
            leftText = itemView.findViewById(R.id.LeftChatTextView);
            rightText = itemView.findViewById(R.id.RightChatTextView);
        }
    }
}
