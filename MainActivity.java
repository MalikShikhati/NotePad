package com.malik.notepad;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    EditText etNote;
    ListView lvNotes;
    Button btCreate, btSave, btDelete;

    ArrayList<String> noteNames;
    ArrayAdapter<String> adapter;
    String currentNote = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        etNote = findViewById(R.id.etNote);
        lvNotes = findViewById(R.id.lvNotes);
        btCreate= findViewById(R.id.btMake);
        btSave = findViewById(R.id.btSave);
        btDelete = findViewById(R.id.btDelete);

        loadNoteList();

        lvNotes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                if (noteNames.get(position).equals("No saved notes")) {
                    return;
                }

                currentNote = noteNames.get(position);
                etNote.setText(readNote(currentNote));

            }
        });

        btCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentNote = null;
                etNote.setText("");
            }
        });

        btSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String text = etNote.getText().toString().trim();

                if (text.isEmpty()) {
                    showToast("Note is empty!");
                    return;
                }

                if (currentNote == null) {
                    currentNote = "Note_" + System.currentTimeMillis() + ".txt";
                }

                saveNote(currentNote,etNote.getText().toString());
                loadNoteList();
                showToast("Saved!");
            }
        });

        btDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (etNote.getText().toString().trim().isEmpty()) {
                    showToast("Nothing to delete!");
                    return;
                }

                if (currentNote != null){
                    deleteNote(currentNote);
                }
                currentNote = null;
                etNote.setText("");
                loadNoteList();
                showToast("Deleted!");
            }
        });
    }

    private void saveNote(String filename, String content) {
        try {
            FileOutputStream fos = openFileOutput(filename, MODE_PRIVATE);
            fos.write(content.getBytes());
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String readNote(String filename) {
        StringBuilder content = new StringBuilder();
        try {
            FileInputStream fis = openFileInput(filename);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            reader.close();
            fis.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return content.toString().trim();
    }

    private void deleteNote(String filename) {
        File file = new File(getFilesDir(), filename);
        if (file.exists()) {
            file.delete();
        }
    }

    private void loadNoteList() {
        File dir = getFilesDir();
        File[] files = dir.listFiles();
        noteNames = new ArrayList<>();

        if (files != null && files.length > 0) {
            for (File file : files) {
                noteNames.add(file.getName());
            }
        } else {
            noteNames.add("No saved notes");
        }


        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, noteNames);
        lvNotes.setAdapter(adapter);
    }

    private void showToast(String message) {
        Toast toast = Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.CENTER, 0, 0); // Center on screen
        toast.show();
    }

}