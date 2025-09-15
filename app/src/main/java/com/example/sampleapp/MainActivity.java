package com.example.sampleapp;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fab;
    boolean isOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fab = findViewById(R.id.fab);

        ArrayList<String> items = new ArrayList<>();
        for (int i = 1; i <= 10; i++) items.add("Item " + i);

        recyclerView.setAdapter(new MyAdapter(items));
        recyclerView.setLayoutManager(new CurvedLayoutManager());

        recyclerView.setVisibility(View.GONE);

        fab.setOnClickListener(v -> {
            if (!isOpen) {
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.GONE);
            }
            isOpen = !isOpen;
        });
    }
}
