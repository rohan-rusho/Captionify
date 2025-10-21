package com.moviesnox.mobiletv;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerTopic;
    private AppCompatButton btnGenerate, btnReset, btnShare;
    private LinearLayout resultsList;
    private View resultsCard;

    // Store last shown captions for sharing
    private String lastShareCaptions = "";

    private static final Map<String, List<String>> topicCaptions = new HashMap<>();
    private static final List<String> defaultCaptions = new ArrayList<>();

    static {
        // Populate topic-to-captions map (example topics)
        topicCaptions.put("Travel", asList(
                "Wander often, wonder always.",
                "Collect moments, not things.",
                "Adventure awaits!",
                "Travel is the only thing you buy that makes you richer.",
                "Let the journey begin."
        ));
        topicCaptions.put("Food", asList(
                "Good food = good mood.",
                "Eating my way through the day.",
                "Life is short, eat dessert first.",
                "Foodie for life.",
                "Savor the flavor."
        ));
        topicCaptions.put("Fitness", asList(
                "No pain, no gain.",
                "Sweat now, shine later.",
                "Stronger every day.",
                "Fitness is not a destination, it's a way of life.",
                "Push yourself because no one else is going to do it for you."
        ));
        topicCaptions.put("Love", asList(
                "All you need is love.",
                "Love the life you live.",
                "You are my today and all of my tomorrows.",
                "Forever and always.",
                "Love is composed of a single soul inhabiting two bodies."
        ));
        topicCaptions.put("Motivation", asList(
                "Dream big, work hard.",
                "Stay focused and never give up.",
                "The best time for new beginnings is now.",
                "Success doesn't just find you. You have to go out and get it.",
                "Make it happen."
        ));

        // Default captions if topic not found
        defaultCaptions.add("Creativity at its best!");
        defaultCaptions.add("Let your story shine.");
        defaultCaptions.add("Capturing the moment.");
        defaultCaptions.add("Express yourself.");
        defaultCaptions.add("Post with purpose.");
    }

    // Helper to create lists
    private static List<String> asList(String... items) {
        List<String> list = new ArrayList<>();
        for (String s : items) list.add(s);
        return list;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerTopic = findViewById(R.id.spinnerTopic);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnReset = findViewById(R.id.btnReset);
        btnShare = findViewById(R.id.btnShare);
        resultsList = findViewById(R.id.resultsList);
        resultsCard = findViewById(R.id.resultsCard);

        // Populate spinner with topics
        List<String> topics = new ArrayList<>(topicCaptions.keySet());
        topics.add(0, "Select a topic"); // Placeholder
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, topics);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTopic.setAdapter(adapter);

        btnGenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateCaptions();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareCaptions();
            }
        });
    }

    private void generateCaptions() {
        String topic = spinnerTopic.getSelectedItem().toString();
        if (TextUtils.isEmpty(topic) || topic.equals("Select a topic")) {
            Toast.makeText(this, "Please select a topic.", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> captions = topicCaptions.get(topic);
        if (captions == null || captions.isEmpty()) {
            captions = defaultCaptions;
        }

        resultsList.removeAllViews();
        StringBuilder shareBuilder = new StringBuilder();
        int count = 0;
        for (String caption : captions) {
            if (count++ >= 4) break; // Show up to 4 captions
            TextView tv = new TextView(this);
            tv.setText("• " + caption);
            tv.setTextSize(16f);
            tv.setTextColor(0xFF222222);
            tv.setPadding(0, 0, 0, 20);
            resultsList.addView(tv);

            shareBuilder.append("• ").append(caption).append("\n");
        }
        lastShareCaptions = shareBuilder.toString().trim();

        resultsCard.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void resetForm() {
        spinnerTopic.setSelection(0);
        resultsList.removeAllViews();
        resultsCard.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
        lastShareCaptions = "";
    }

    private void shareCaptions() {
        if (TextUtils.isEmpty(lastShareCaptions)) {
            Toast.makeText(this, "No captions to share.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, lastShareCaptions);
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Share caption ideas"));
    }
}