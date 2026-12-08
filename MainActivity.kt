package com.tini.music

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.database.Cursor
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.drawable.GradientDrawable

data class Track(val id: Long, val title: String, val artist: String, val uri: Uri)

class MainActivity : Activity() {
    private val tracks = mutableListOf<Track>()
    private var player: MediaPlayer? = null
    private var current = -1
    private lateinit var list: LinearLayout
    private lateinit var nowTitle: TextView
    private lateinit var nowArtist: TextView
    private lateinit var playButton: Button
    private val cream = Color.rgb(246, 239, 220)
    private val ink = Color.rgb(37, 43, 39)
    private val green = Color.rgb(28, 75, 61)
    private val gold = Color.rgb(190, 148, 75)
    private val burgundy = Color.rgb(112, 42, 48)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ink
        window.navigationBarColor = ink
        window.decorView.systemUiVisibility = 0
        buildUi()
        requestAudioAccess()
    }

    private fun requestAudioAccess() {
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
                         else Manifest.permission.READ_EXTERNAL_STORAGE
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(permission), 44)
        } else loadTracks()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 44 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) loadTracks()
        else showEmpty("Müziklerine erişim izni verilmedi.")
    }

    private fun buildUi() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(22, 26, 22, 20)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(green, ink)).apply {
                cornerRadii = floatArrayOf(0f,0f,28f,28f,0f,0f,28f,28f)
            }
        }
        val ornament = TextView(this).apply {
            text = "❖   ✦   ❖"
            textSize = 18f
            setTextColor(gold)
        }
        val brand = TextView(this).apply {
            text = "Tını"
            textSize = 38f
            typeface = Typeface.create("serif", Typeface.BOLD)
            setTextColor(cream)
        }
        val subtitle = TextView(this).apply {
            text = "MÜZİĞİNİN NAZİK TINISI"
            textSize = 10f
            letterSpacing = .22f
            setTextColor(gold)
        }
        header.addView(ornament); header.addView(brand); header.addView(subtitle)
        outer.addView(header, LinearLayout.LayoutParams(-1, 150))

        val section = TextView(this).apply {
            text = "KÜTÜPHANEM"
            textSize = 12f
            letterSpacing = .15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(burgundy)
            setPadding(22, 22, 22, 8)
        }
        outer.addView(section)
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(14, 0, 14, 12) }
        scroll.addView(list)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val playerPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 16)
            background = GradientDrawable().apply { setColor(ink); cornerRadius = 22f }
        }
        nowTitle = TextView(this).apply { text = "Henüz parça seçilmedi"; textSize = 16f; typeface = Typeface.DEFAULT_BOLD; setTextColor(cream) }
        nowArtist = TextView(this).apply { text = "Cihazındaki müzikler burada"; textSize = 12f; setTextColor(gold) }
        playButton = Button(this).apply {
            text = "▶  ÇAL"
            setTextColor(cream)
            backgroundTintList = android.content.res.ColorStateList.valueOf(green)
            setOnClickListener { togglePlayback() }
        }
        playerPanel.addView(nowTitle)
        playerPanel.addView(nowArtist)
        playerPanel.addView(playButton)
        val bottom = LinearLayout(this).apply { setPadding(14, 8, 14, 12); setBackgroundColor(cream) }
        bottom.addView(playerPanel, LinearLayout.LayoutParams(-1, -2))
        outer.addView(bottom)
        setContentView(outer)
    }

    private fun loadTracks() {
        tracks.clear()
        val collection = if (Build.VERSION.SDK_INT >= 29) MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                         else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val cursor: Cursor? = contentResolver.query(collection, projection, selection, null, sort)
        cursor?.use {
            val idCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            while (it.moveToNext()) {
                val id = it.getLong(idCol)
                val uri = Uri.withAppendedPath(collection, id.toString())
                tracks.add(Track(id, it.getString(titleCol) ?: "Bilinmeyen parça",
                    it.getString(artistCol)?.takeIf { a -> a != "<unknown>" } ?: "Bilinmeyen sanatçı", uri))
            }
        }
        renderTracks()
    }

    private fun renderTracks() {
        list.removeAllViews()
        if (tracks.isEmpty()) { showEmpty("Cihazında müzik dosyası bulunamadı."); return }
        tracks.forEachIndexed { index, track ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(14, 12, 14, 12)
                background = GradientDrawable().apply { setColor(Color.rgb(255, 251, 239)); cornerRadius = 16f; setStroke(1, Color.rgb(225, 214, 190)) }
                setOnClickListener { playTrack(index) }
            }
            val disc = TextView(this).apply {
                text = "♫"; textSize = 22f; gravity = Gravity.CENTER; setTextColor(gold)
                background = GradientDrawable().apply { setColor(green); shape = GradientDrawable.OVAL }
            }
            row.addView(disc, LinearLayout.LayoutParams(46, 46))
            val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 0, 0, 0) }
            labels.addView(TextView(this).apply { text = track.title; textSize = 15f; typeface = Typeface.DEFAULT_BOLD; setTextColor(ink); maxLines = 1 })
            labels.addView(TextView(this).apply { text = track.artist; textSize = 12f; setTextColor(Color.DKGRAY); maxLines = 1 })
            row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(TextView(this).apply { text = "▶"; setTextColor(burgundy); textSize = 17f })
            val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = 8
            list.addView(row, lp)
        }
    }

    private fun showEmpty(message: String) {
        if (!::list.isInitialized) return
        list.removeAllViews()
        list.addView(TextView(this).apply {
            text = "$message\n\nMP3, M4A, FLAC ve cihazın tanıdığı diğer ses dosyaları taranır."
            textSize = 15f; setTextColor(ink); setPadding(12, 24, 12, 24)
        })
    }

    private fun playTrack(index: Int) {
        if (index !in tracks.indices) return
        try {
            player?.release()
            current = index
            player = MediaPlayer().apply {
                setDataSource(this@MainActivity, tracks[index].uri)
                setOnCompletionListener { nextTrack() }
                prepare()
                start()
            }
            nowTitle.text = tracks[index].title
            nowArtist.text = tracks[index].artist
            playButton.text = "Ⅱ  DURAKLAT"
        } catch (e: Exception) {
            Toast.makeText(this, "Bu parça çalınamadı.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun togglePlayback() {
        val p = player
        if (p == null) {
            if (tracks.isNotEmpty()) playTrack(0)
            return
        }
        if (p.isPlaying) { p.pause(); playButton.text = "▶  DEVAM ET" }
        else { p.start(); playButton.text = "Ⅱ  DURAKLAT" }
    }

    private fun nextTrack() {
        if (tracks.isNotEmpty()) playTrack((current + 1) % tracks.size)
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
