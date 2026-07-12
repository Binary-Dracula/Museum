package com.school.museum

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

class SavedImagesAdapter(private val context: Context, private val items: List<String>) : RecyclerView.Adapter<SavedImagesAdapter.SavedImageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedImageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_saved_image, parent, false)
        return SavedImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: SavedImageViewHolder, position: Int) {
        val item = items[position]
        if (item.startsWith("content:") || item.startsWith("file:")) {
            Glide.with(holder.imageView.context).load(Uri.parse(item)).into(holder.imageView)
        } else {
            val bitmap = loadBitmapFromAssets(holder.imageView.context, item)
            bitmap?.let {
                holder.imageView.setImageBitmap(it)
            }
        }

        holder.imageView.setOnClickListener {
            handleImageClick(item)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class SavedImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.saved_image)
    }
    
    private fun loadBitmapFromAssets(context: Context, fileName: String): android.graphics.Bitmap? {
        return try {
            val inputStream = context.assets.open(fileName)
            val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            bitmap
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
    
    private fun handleImageClick(fileName: String) {
        if (fileName.startsWith("content:") || fileName.startsWith("file:")) {
            val intent = Intent(context, IntroductionActivity::class.java)
            intent.putExtra("IMAGE_URI", fileName)
            intent.putExtra("TOPIC", "Historical Background")
            context.startActivity(intent)
            return
        }
        try {
            val inputStream: InputStream = context.assets.open(fileName)
            val outputFile = File(context.cacheDir, fileName)
            val outputStream = FileOutputStream(outputFile)
            
            val buffer = ByteArray(1024)
            var length: Int
            while (inputStream.read(buffer).also { length = it } > 0) {
                outputStream.write(buffer, 0, length)
            }
            
            outputStream.close()
            inputStream.close()
            
            val imageUri: Uri = Uri.fromFile(outputFile)
            val intent = Intent(context, IntroductionActivity::class.java)
            intent.putExtra("IMAGE_URI", imageUri.toString())
            intent.putExtra("TOPIC", "Historical Background")
            context.startActivity(intent)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
