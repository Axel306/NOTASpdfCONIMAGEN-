package com.xime.notaspdfconimagen;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.WindowManager;
import android.widget.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    EditText etTitulo, etContenido;
    Button btnSeleccionarImagen, btnGuardarPDF;
    Uri imagenUri = null;
    private static final int PICK_IMAGE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        //ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
        //Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
        // v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
        // return insets;
        // });

        etTitulo = findViewById(R.id.etTitulo);
        etContenido = findViewById(R.id.etContenido);
        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);
        btnGuardarPDF = findViewById(R.id.btnGuardarPDF);

        btnSeleccionarImagen.setOnClickListener(v -> seleccionarImagen());
        btnGuardarPDF.setOnClickListener(v -> generarPDF());

    }

    private void seleccionarImagen(){
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int resquestCode, int resultCode, Intent data){
        super.onActivityResult(resquestCode, resultCode, data);
        if(resquestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null){
            imagenUri = data.getData();
            Toast.makeText(this, "Imagen seleccionada corecctamente",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void generarPDF(){
        String titulo = etTitulo.getText().toString().trim();
        String contenido = etContenido.getText().toString();

        if(titulo.isEmpty()){
            Toast.makeText(this, "Agregar un título para la nota", Toast.LENGTH_SHORT).show();
            return;
        }

        PdfDocument documento = new PdfDocument();
        PdfDocument.PageInfo infoPagina = new PdfDocument.PageInfo.Builder(400, 600, 1).create();
        PdfDocument.Page pagina = documento.startPage(infoPagina);

        Canvas canvas = pagina.getCanvas();
        Paint paint = new Paint();
        paint.setTextSize(14);

        int x = 10, y = 25;
        canvas.drawText("Titulo" + titulo, x, y, paint);
        y += 30;

        for (String linea : contenido.split("\n")){
            canvas.drawText(linea, x, y, paint);
            y +=20;
        }

        //Dibujar imagen sin exista
        if(imagenUri != null){
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imagenUri);
                Bitmap imagenEscalaba = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
                canvas.drawBitmap(imagenEscalaba, 10, y + 20, paint);
                y += imagenEscalaba.getHeight() + 30;
            }catch (IOException e){
                e.printStackTrace();
            }
        }


        documento.finishPage(pagina);

        File archivoPDF = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                titulo.replace("","_") + ".pdf");

        try{
            documento.writeTo(new FileOutputStream(archivoPDF));
            Toast.makeText(this, "PDF guardado en: " + archivoPDF.getAbsolutePath(),
                    Toast.LENGTH_LONG).show();
        }catch (IOException e){
            Toast.makeText(this, "Error al guardar PDF", Toast.LENGTH_SHORT).show();
        }

        documento.close();

    }


}