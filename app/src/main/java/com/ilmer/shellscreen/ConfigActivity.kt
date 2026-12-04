package com.ilmer.shellscreen

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.LocaleListCompat
import java.io.File
import java.io.FileOutputStream

class ConfigActivity : AppCompatActivity() {

    private lateinit var rootLayoutConfig: LinearLayout
    private lateinit var barraGuardarFija: LinearLayout
    private lateinit var btnRegresarTop: TextView
    private lateinit var txtTituloConfig: TextView

    private lateinit var grupoTipoFondo: RadioGroup
    private lateinit var radioFondoSolido: RadioButton
    private lateinit var radioFondoImagen: RadioButton
    private lateinit var radioFondoDegradado: RadioButton
    private lateinit var panelSolidoFondo: LinearLayout
    private lateinit var panelImagenFondo: LinearLayout
    private lateinit var panelDegradadoFondo: LinearLayout

    private lateinit var btnElegirColorFondo: TextView
    private lateinit var btnElegirImagen: TextView
    private lateinit var btnQuitarImagen: TextView
    private lateinit var txtEstadoImagen: TextView
    private lateinit var seekOscurecerImagen: SeekBar

    private lateinit var vistaPreviaDegradado: View
    private lateinit var btnColorGrad1: TextView
    private lateinit var btnColorGrad2: TextView
    private lateinit var btnColorGrad3: TextView
    private lateinit var btnQuitarGrad3: TextView

    private lateinit var btnElegirColorTexto: TextView
    private lateinit var btnElegirColorWidget: TextView

    private lateinit var radioIconoOcultar: RadioButton
    private lateinit var radioIconoOriginal: RadioButton
    private lateinit var radioIconoCoreScreen: RadioButton
    private lateinit var radioIconoAndroid: RadioButton
    private lateinit var inputTamanoIconoFavorito: EditText
    private lateinit var inputTamanoIconoVisibles: EditText

    private lateinit var grupoModoVistaApps: RadioGroup
    private lateinit var radioModoLista: RadioButton
    private lateinit var radioModoSoloIconos: RadioButton
    private lateinit var radioModoSoloIconosSinTexto: RadioButton
    private lateinit var panelSoloIconos: LinearLayout
    private lateinit var inputColumnasCuadricula: EditText
    private lateinit var checkUsarFondoIcono: CheckBox
    private lateinit var btnElegirColorFondoIcono: TextView
    private lateinit var inputRadioFondoIcono: EditText
    private lateinit var btnElegirColorTextoIcono: TextView

    private lateinit var inputTamanoFuente: EditText

    private lateinit var radioMono: RadioButton
    private lateinit var radioSans: RadioButton
    private lateinit var radioSerif: RadioButton

    private lateinit var radioRelojDigital: RadioButton
    private lateinit var radioRelojAnalogico: RadioButton

    private lateinit var radioIdiomaSistema: RadioButton
    private lateinit var radioIdiomaEs: RadioButton
    private lateinit var radioIdiomaEn: RadioButton
    private lateinit var radioIdiomaPt: RadioButton
    private lateinit var radioIdiomaDe: RadioButton
    private lateinit var radioIdiomaFr: RadioButton

    private lateinit var checkBuscarEnTodas: CheckBox
    private lateinit var contenedorFavoritas: LinearLayout
    private lateinit var contenedorAppsPantalla: LinearLayout

    private lateinit var headersAcordeon: List<TextView>
    private lateinit var contentsAcordeon: List<LinearLayout>
    private lateinit var editsCampos: List<EditText>
    private lateinit var btnSeleccionarLauncher: TextView
    private lateinit var btnGuardar: TextView

    private val listaNombresApps = mutableListOf<String>()
    private val checksFavoritas = mutableListOf<CheckBox>()
    private val checksPantalla = mutableListOf<CheckBox>()

    private var colorFondoSeleccionado = "#000000"
    private var colorTextoSeleccionado = "#00FF00"
    private var colorWidgetSeleccionado = "#FFFFFF"
    private var colorFondoIconoSeleccionado = "#161B24"
    private var colorTextoIconoSeleccionado = "#FFFFFF"

    private var colorGrad1 = "#000000"
    private var colorGrad2 = "#111827"
    private var colorGrad3: String? = null

    private var rutaImagenFondoActual: String = ""
    private lateinit var fuenteJakartaRegular: Typeface
    private lateinit var familiaFuente: Typeface
    private var tamanoFuenteActual: Float = 14f

    private val selectorImagenLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val rutaGuardada = copiarImagenAAlmacenamientoInterno(uri)
            if (rutaGuardada != null) {
                rutaImagenFondoActual = rutaGuardada
                txtEstadoImagen.text = File(rutaGuardada).name
            } else {
                Toast.makeText(this, getString(R.string.msg_error_abrir), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fuenteJakartaRegular = ResourcesCompat.getFont(this, R.font.plus_jakarta_regular) ?: Typeface.SANS_SERIF
        familiaFuente = fuenteJakartaRegular

        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                )
        setContentView(R.layout.activity_config)

        vincularVistas()
        configurarAcordeones()
        configurarBotonesSelectorColor()
        configurarControlesFondo()
        configurarControlesSoloIconos()

        cargarListaDeAplicacionesInstaladas()
        cargarConfiguracionesUI()

        btnRegresarTop.setOnClickListener { finish() }
        btnSeleccionarLauncher.setOnClickListener { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
        btnGuardar.setOnClickListener { guardarConfiguracion() }
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    private fun vincularVistas() {
        rootLayoutConfig = findViewById(R.id.rootLayoutConfig)
        barraGuardarFija = findViewById(R.id.barraGuardarFija)
        btnRegresarTop = findViewById(R.id.btnRegresarTop)
        txtTituloConfig = findViewById(R.id.txtTituloConfig)

        grupoTipoFondo = findViewById(R.id.grupoTipoFondo)
        radioFondoSolido = findViewById(R.id.radioFondoSolido)
        radioFondoImagen = findViewById(R.id.radioFondoImagen)
        radioFondoDegradado = findViewById(R.id.radioFondoDegradado)
        panelSolidoFondo = findViewById(R.id.panelSolidoFondo)
        panelImagenFondo = findViewById(R.id.panelImagenFondo)
        panelDegradadoFondo = findViewById(R.id.panelDegradadoFondo)

        btnElegirColorFondo = findViewById(R.id.btnElegirColorFondo)
        btnElegirImagen = findViewById(R.id.btnElegirImagen)
        btnQuitarImagen = findViewById(R.id.btnQuitarImagen)
        txtEstadoImagen = findViewById(R.id.txtEstadoImagen)
        seekOscurecerImagen = findViewById(R.id.seekOscurecerImagen)

        vistaPreviaDegradado = findViewById(R.id.vistaPreviaDegradado)
        btnColorGrad1 = findViewById(R.id.btnColorGrad1)
        btnColorGrad2 = findViewById(R.id.btnColorGrad2)
        btnColorGrad3 = findViewById(R.id.btnColorGrad3)
        btnQuitarGrad3 = findViewById(R.id.btnQuitarGrad3)

        btnElegirColorTexto = findViewById(R.id.btnElegirColorTexto)
        btnElegirColorWidget = findViewById(R.id.btnElegirColorWidget)

        radioIconoOcultar = findViewById(R.id.radioIconoOcultar)
        radioIconoOriginal = findViewById(R.id.radioIconoOriginal)
        radioIconoCoreScreen = findViewById(R.id.radioIconoCoreScreen)
        radioIconoAndroid = findViewById(R.id.radioIconoAndroid)
        inputTamanoIconoFavorito = findViewById(R.id.inputTamanoIconoFavorito)
        inputTamanoIconoVisibles = findViewById(R.id.inputTamanoIconoVisibles)

        grupoModoVistaApps = findViewById(R.id.grupoModoVistaApps)
        radioModoLista = findViewById(R.id.radioModoLista)
        radioModoSoloIconos = findViewById(R.id.radioModoSoloIconos)
        radioModoSoloIconosSinTexto = findViewById(R.id.radioModoSoloIconosSinTexto)
        panelSoloIconos = findViewById(R.id.panelSoloIconos)
        inputColumnasCuadricula = findViewById(R.id.inputColumnasCuadricula)
        checkUsarFondoIcono = findViewById(R.id.checkUsarFondoIcono)
        btnElegirColorFondoIcono = findViewById(R.id.btnElegirColorFondoIcono)
        inputRadioFondoIcono = findViewById(R.id.inputRadioFondoIcono)
        btnElegirColorTextoIcono = findViewById(R.id.btnElegirColorTextoIcono)

        inputTamanoFuente = findViewById(R.id.inputTamanoFuente)

        radioMono = findViewById(R.id.radioMono)
        radioSans = findViewById(R.id.radioSans)
        radioSerif = findViewById(R.id.radioSerif)

        radioRelojDigital = findViewById(R.id.radioRelojDigital)
        radioRelojAnalogico = findViewById(R.id.radioRelojAnalogico)

        radioIdiomaSistema = findViewById(R.id.radioIdiomaSistema)
        radioIdiomaEs = findViewById(R.id.radioIdiomaEs)
        radioIdiomaEn = findViewById(R.id.radioIdiomaEn)
        radioIdiomaPt = findViewById(R.id.radioIdiomaPt)
        radioIdiomaDe = findViewById(R.id.radioIdiomaDe)
        radioIdiomaFr = findViewById(R.id.radioIdiomaFr)

        checkBuscarEnTodas = findViewById(R.id.checkBuscarEnTodas)
        contenedorFavoritas = findViewById(R.id.contenedorFavoritas)
        contenedorAppsPantalla = findViewById(R.id.contenedorAppsPantalla)

        btnSeleccionarLauncher = findViewById(R.id.btnSeleccionarLauncher)
        btnGuardar = findViewById(R.id.btnGuardar)

        headersAcordeon = listOf(
            findViewById(R.id.headerFondo),
            findViewById(R.id.headerColores),
            findViewById(R.id.headerIconos),
            findViewById(R.id.headerFavoritas),
            findViewById(R.id.headerVisibles),
            findViewById(R.id.headerFuentes),
            findViewById(R.id.headerReloj),
            findViewById(R.id.headerIdioma)
        )

        contentsAcordeon = listOf(
            findViewById(R.id.contentFondo),
            findViewById(R.id.contentColores),
            findViewById(R.id.contentIconos),
            findViewById(R.id.contentFavoritas),
            findViewById(R.id.contentVisibles),
            findViewById(R.id.contentFuentes),
            findViewById(R.id.contentReloj),
            findViewById(R.id.contentIdioma)
        )

        editsCampos = listOf(
            inputTamanoIconoFavorito,
            inputTamanoIconoVisibles,
            inputColumnasCuadricula,
            inputRadioFondoIcono,
            inputTamanoFuente
        )
    }

    private fun configurarAcordeones() {
        for (i in headersAcordeon.indices) {
            val header = headersAcordeon[i]
            val content = contentsAcordeon[i]
            header.setOnClickListener {
                content.visibility = if (content.visibility == View.GONE) View.VISIBLE else View.GONE
            }
        }
    }

    private fun configurarControlesSoloIconos() {
        grupoModoVistaApps.setOnCheckedChangeListener { _, checkedId ->
            panelSoloIconos.visibility = if (
                checkedId == R.id.radioModoSoloIconos || checkedId == R.id.radioModoSoloIconosSinTexto
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    private fun configurarBotonesSelectorColor() {
        btnElegirColorFondo.setOnClickListener {
            mostrarDialogoColorPicker(colorFondoSeleccionado) { nuevoHex ->
                colorFondoSeleccionado = nuevoHex
                actualizarBotonesYVistaPrevia()
            }
        }

        btnElegirColorTexto.setOnClickListener {
            mostrarDialogoColorPicker(colorTextoSeleccionado) { nuevoHex ->
                colorTextoSeleccionado = nuevoHex
                actualizarBotonesYVistaPrevia()
            }
        }

        btnElegirColorWidget.setOnClickListener {
            mostrarDialogoColorPicker(colorWidgetSeleccionado) { nuevoHex ->
                colorWidgetSeleccionado = nuevoHex
                actualizarBotonesYVistaPrevia()
            }
        }

        btnElegirColorFondoIcono.setOnClickListener {
            mostrarDialogoColorPicker(colorFondoIconoSeleccionado) { nuevoHex ->
                colorFondoIconoSeleccionado = nuevoHex
                actualizarBotonesYVistaPrevia()
            }
        }

        btnElegirColorTextoIcono.setOnClickListener {
            mostrarDialogoColorPicker(colorTextoIconoSeleccionado) { nuevoHex ->
                colorTextoIconoSeleccionado = nuevoHex
                actualizarBotonesYVistaPrevia()
            }
        }

        btnColorGrad1.setOnClickListener {
            mostrarDialogoColorPicker(colorGrad1) { nuevoHex ->
                colorGrad1 = nuevoHex
                actualizarDegradadoUI()
            }
        }

        btnColorGrad2.setOnClickListener {
            mostrarDialogoColorPicker(colorGrad2) { nuevoHex ->
                colorGrad2 = nuevoHex
                actualizarDegradadoUI()
            }
        }

        btnColorGrad3.setOnClickListener {
            val inicial = colorGrad3 ?: "#1E3A8A"
            mostrarDialogoColorPicker(inicial) { nuevoHex ->
                colorGrad3 = nuevoHex
                actualizarDegradadoUI()
            }
        }

        btnQuitarGrad3.setOnClickListener {
            colorGrad3 = null
            actualizarDegradadoUI()
        }
    }

    private fun colorContrasteTexto(colorFondoInt: Int): Int {
        val luminancia = (0.299 * Color.red(colorFondoInt) +
                0.587 * Color.green(colorFondoInt) +
                0.114 * Color.blue(colorFondoInt)) / 255.0
        return if (luminancia > 0.52) Color.BLACK else Color.WHITE
    }

    private fun estilizarBotonColor(boton: TextView, hex: String) {
        val colorInt = try {
            Color.parseColor(hex)
        } catch (_: Exception) {
            Color.BLACK
        }
        boton.text = hex.uppercase()
        boton.setTextColor(colorContrasteTexto(colorInt))
        boton.setTypeface(familiaFuente, Typeface.NORMAL)
        boton.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(8).toFloat()
            setColor(colorInt)
            setStroke(3, Color.argb(140, 255, 255, 255))
        }
    }

    private fun actualizarDegradadoUI() {
        estilizarBotonColor(btnColorGrad1, colorGrad1)
        estilizarBotonColor(btnColorGrad2, colorGrad2)

        val g3 = colorGrad3
        if (g3 != null) {
            estilizarBotonColor(btnColorGrad3, g3)
            btnQuitarGrad3.visibility = View.VISIBLE
        } else {
            btnColorGrad3.text = "+ 3er color"
            btnColorGrad3.setTextColor(Color.WHITE)
            btnColorGrad3.setTypeface(familiaFuente, Typeface.NORMAL)
            btnColorGrad3.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(8).toFloat()
                setColor(Color.parseColor("#181818"))
                setStroke(2, Color.argb(110, 255, 255, 255))
            }
            btnQuitarGrad3.visibility = View.GONE
        }

        val coloresLista = mutableListOf<Int>()
        try {
            coloresLista.add(Color.parseColor(colorGrad1))
            coloresLista.add(Color.parseColor(colorGrad2))
            if (g3 != null) {
                coloresLista.add(Color.parseColor(g3))
            }
        } catch (_: Exception) {
            coloresLista.clear()
            coloresLista.add(Color.BLACK)
            coloresLista.add(Color.DKGRAY)
        }

        vistaPreviaDegradado.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            coloresLista.toIntArray()
        ).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(8).toFloat()
            setStroke(2, Color.argb(120, 255, 255, 255))
        }
    }

    private fun actualizarBotonesYVistaPrevia() {
        estilizarBotonColor(btnElegirColorFondo, colorFondoSeleccionado)
        estilizarBotonColor(btnElegirColorTexto, colorTextoSeleccionado)
        estilizarBotonColor(btnElegirColorWidget, colorWidgetSeleccionado)
        estilizarBotonColor(btnElegirColorFondoIcono, colorFondoIconoSeleccionado)
        estilizarBotonColor(btnElegirColorTextoIcono, colorTextoIconoSeleccionado)
        actualizarDegradadoUI()
        aplicarColoresYTipografia(colorFondoSeleccionado, colorTextoSeleccionado)
    }

    private fun mostrarDialogoColorPicker(colorInicialHex: String, onColorConfirmado: (String) -> Unit) {
        val colorInicialInt = try {
            Color.parseColor(colorInicialHex)
        } catch (_: Exception) {
            Color.parseColor("#27DAF5")
        }

        val hsv = FloatArray(3)
        Color.colorToHSV(colorInicialInt, hsv)
        var hue = hsv[0]
        var sat = hsv[1]
        var valBrillo = hsv[2]
        var actualizandoTexto = false

        val raizDialogo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(12))
        }

        val muestraActual = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(32), dpToPx(32)).apply {
                marginEnd = dpToPx(10)
            }
        }

        val inputHex = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setText(String.format("#%06X", 0xFFFFFF and colorInicialInt))
            setTextColor(Color.BLACK)
            textSize = 15f
            maxLines = 1
            setHorizontallyScrolling(true)
        }

        val cuadroSV = object : View(this) {
            private val paintBaseHue = Paint()
            private val paintSat = Paint()
            private val paintVal = Paint()
            private val paintCursor = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 6f
                color = Color.WHITE
            }
            private val paintCursorBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(170, 0, 0, 0)
            }

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val w = width.toFloat()
                val h = height.toFloat()
                if (w <= 0f || h <= 0f) return

                paintBaseHue.color = Color.HSVToColor(floatArrayOf(hue, 1f, 1f))
                canvas.drawRect(0f, 0f, w, h, paintBaseHue)

                paintSat.shader = LinearGradient(
                    0f, 0f, w, 0f,
                    Color.WHITE, Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paintSat)

                paintVal.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    Color.TRANSPARENT, Color.BLACK,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paintVal)

                val cx = (sat * w).coerceIn(0f, w)
                val cy = ((1f - valBrillo) * h).coerceIn(0f, h)
                val radio = dpToPx(8).toFloat()
                canvas.drawCircle(cx, cy, radio + 2f, paintCursorBorde)
                canvas.drawCircle(cx, cy, radio, paintCursor)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(190)
            ).apply {
                bottomMargin = dpToPx(12)
            }
        }

        val barraMatiz = object : View(this) {
            private val paintBarra = Paint()
            private val paintCursor = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 5f
                color = Color.WHITE
            }
            private val paintCursorBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(170, 0, 0, 0)
            }

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val w = width.toFloat()
                val h = height.toFloat()
                if (w <= 0f || h <= 0f) return

                val espectro = IntArray(361) { idx ->
                    Color.HSVToColor(floatArrayOf(idx.toFloat(), 1f, 1f))
                }
                paintBarra.shader = LinearGradient(0f, 0f, w, 0f, espectro, null, Shader.TileMode.CLAMP)
                val r = h / 2f
                canvas.drawRoundRect(0f, 0f, w, h, r, r, paintBarra)

                val posX = ((hue / 360f) * w).coerceIn(r, (w - r).coerceAtLeast(r))
                canvas.drawCircle(posX, r, r - 1f, paintCursorBorde)
                canvas.drawCircle(posX, r, r - 2.5f, paintCursor)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(22)
            ).apply {
                bottomMargin = dpToPx(14)
            }
        }

        fun refrescarDesdeHSV(sincronizarTexto: Boolean) {
            val col = Color.HSVToColor(floatArrayOf(hue, sat, valBrillo))
            muestraActual.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(col)
                setStroke(2, Color.argb(90, 0, 0, 0))
            }
            if (sincronizarTexto && !actualizandoTexto) {
                actualizandoTexto = true
                inputHex.setText(String.format("#%06X", 0xFFFFFF and col))
                actualizandoTexto = false
            }
            cuadroSV.invalidate()
            barraMatiz.invalidate()
        }

        cuadroSV.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    val w = v.width.toFloat().coerceAtLeast(1f)
                    val h = v.height.toFloat().coerceAtLeast(1f)
                    sat = (event.x / w).coerceIn(0f, 1f)
                    valBrillo = (1f - (event.y / h)).coerceIn(0f, 1f)
                    refrescarDesdeHSV(sincronizarTexto = true)
                    true
                }
                else -> false
            }
        }

        barraMatiz.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    val w = v.width.toFloat().coerceAtLeast(1f)
                    hue = ((event.x / w) * 360f).coerceIn(0f, 360f)
                    refrescarDesdeHSV(sincronizarTexto = true)
                    true
                }
                else -> false
            }
        }

        inputHex.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (actualizandoTexto) return
                val raw = s?.toString()?.trim() ?: return
                val conHash = if (raw.startsWith("#")) raw else "#$raw"
                if (conHash.length == 7) {
                    try {
                        val parsed = Color.parseColor(conHash)
                        val tmpHsv = FloatArray(3)
                        Color.colorToHSV(parsed, tmpHsv)
                        hue = tmpHsv[0]
                        sat = tmpHsv[1]
                        valBrillo = tmpHsv[2]
                        refrescarDesdeHSV(sincronizarTexto = false)
                    } catch (_: Exception) {
                    }
                }
            }
        })

        val filaInferior = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        filaInferior.addView(muestraActual)
        filaInferior.addView(inputHex)

        raizDialogo.addView(cuadroSV)
        raizDialogo.addView(barraMatiz)
        raizDialogo.addView(filaInferior)

        refrescarDesdeHSV(sincronizarTexto = false)

        AlertDialog.Builder(this)
            .setView(raizDialogo)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val finalColor = Color.HSVToColor(floatArrayOf(hue, sat, valBrillo))
                onColorConfirmado(String.format("#%06X", 0xFFFFFF and finalColor))
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun configurarControlesFondo() {
        grupoTipoFondo.setOnCheckedChangeListener { _, checkedId ->
            actualizarVisibilidadPanelFondo(checkedId)
        }

        btnElegirImagen.setOnClickListener {
            selectorImagenLauncher.launch("image/*")
        }

        btnQuitarImagen.setOnClickListener {
            eliminarArchivoImagenFondo()
            rutaImagenFondoActual = ""
            txtEstadoImagen.text = ""
        }
    }

    private fun actualizarVisibilidadPanelFondo(checkedId: Int) {
        panelSolidoFondo.visibility = if (checkedId == R.id.radioFondoSolido) View.VISIBLE else View.GONE
        panelImagenFondo.visibility = if (checkedId == R.id.radioFondoImagen) View.VISIBLE else View.GONE
        panelDegradadoFondo.visibility = if (checkedId == R.id.radioFondoDegradado) View.VISIBLE else View.GONE
    }

    private fun copiarImagenAAlmacenamientoInterno(uri: Uri): String? {
        return try {
            contentResolver.openInputStream(uri)?.use { input ->
                val bmp = BitmapFactory.decodeStream(input) ?: return null
                val destino = File(filesDir, "corescreen_wallpaper.jpg")
                FileOutputStream(destino).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                bmp.recycle()
                destino.absolutePath
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun eliminarArchivoImagenFondo() {
        try {
            val archivo = File(filesDir, "corescreen_wallpaper.jpg")
            if (archivo.exists()) {
                archivo.delete()
            }
        } catch (_: Exception) {
        }
    }

    private fun cargarListaDeAplicacionesInstaladas() {
        val pm = packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        for (info in pm.queryIntentActivities(mainIntent, 0)) {
            val label = info.loadLabel(pm).toString()
            if (!listaNombresApps.contains(label)) {
                listaNombresApps.add(label)
            }
        }
        listaNombresApps.sortWith(String.CASE_INSENSITIVE_ORDER)
    }

    private fun cargarConfiguracionesUI() {
        val prefs = getSharedPreferences("ShellScreenPrefs", Context.MODE_PRIVATE)

        colorFondoSeleccionado = prefs.getString("colorFondo", "#000000") ?: "#000000"
        colorTextoSeleccionado = prefs.getString("colorTexto", "#00FF00") ?: "#00FF00"
        colorWidgetSeleccionado = prefs.getString("colorWidget", "#FFFFFF") ?: "#FFFFFF"
        colorFondoIconoSeleccionado = prefs.getString("colorFondoIcono", "#161B24") ?: "#161B24"
        colorTextoIconoSeleccionado = prefs.getString("colorTextoIcono", "#FFFFFF") ?: "#FFFFFF"

        val tipoFondo = prefs.getString("tipoFondo", "solido") ?: "solido"
        when (tipoFondo) {
            "imagen" -> radioFondoImagen.isChecked = true
            "degradado" -> radioFondoDegradado.isChecked = true
            else -> radioFondoSolido.isChecked = true
        }
        actualizarVisibilidadPanelFondo(grupoTipoFondo.checkedRadioButtonId)

        rutaImagenFondoActual = prefs.getString("rutaImagenFondo", "") ?: ""
        if (rutaImagenFondoActual.isNotBlank() && File(rutaImagenFondoActual).exists()) {
            txtEstadoImagen.text = File(rutaImagenFondoActual).name
        } else {
            rutaImagenFondoActual = ""
            txtEstadoImagen.text = ""
        }

        val oscurecer = prefs.getInt("oscurecerImagen", 45).coerceIn(0, 90)
        seekOscurecerImagen.progress = oscurecer

        val coloresDegradadoRaw = prefs.getString("coloresDegradado", "#000000, #111827") ?: "#000000, #111827"
        val partesGrad = coloresDegradadoRaw.split(",")
            .map { it.trim().uppercase() }
            .filter { validarColor(it) }
        colorGrad1 = partesGrad.getOrElse(0) { "#000000" }
        colorGrad2 = partesGrad.getOrElse(1) { "#111827" }
        colorGrad3 = if (partesGrad.size >= 3) partesGrad[2] else null

        when (prefs.getString("estiloIconos", "corescreen")) {
            "ocultar" -> radioIconoOcultar.isChecked = true
            "original" -> radioIconoOriginal.isChecked = true
            "android" -> radioIconoAndroid.isChecked = true
            else -> radioIconoCoreScreen.isChecked = true
        }
        val tamFav = prefs.getInt("tamanoIconoFavorito", 64).coerceIn(24, 160)
        val tamVis = prefs.getInt("tamanoIconoVisibles", 40).coerceIn(16, 120)
        inputTamanoIconoFavorito.setText(tamFav.toString())
        inputTamanoIconoVisibles.setText(tamVis.toString())

        when (prefs.getString("modoVistaApps", "lista")) {
            "solo_iconos" -> {
                radioModoSoloIconos.isChecked = true
                panelSoloIconos.visibility = View.VISIBLE
            }
            "solo_iconos_sin_texto" -> {
                radioModoSoloIconosSinTexto.isChecked = true
                panelSoloIconos.visibility = View.VISIBLE
            }
            else -> {
                radioModoLista.isChecked = true
                panelSoloIconos.visibility = View.GONE
            }
        }

        val columnas = prefs.getInt("columnasCuadricula", 3).coerceIn(2, 6)
        inputColumnasCuadricula.setText(columnas.toString())
        checkUsarFondoIcono.isChecked = prefs.getBoolean("usarFondoIcono", true)
        val radioFondoIcono = prefs.getInt("radioFondoIcono", 12).coerceIn(0, 32)
        inputRadioFondoIcono.setText(radioFondoIcono.toString())

        tamanoFuenteActual = (prefs.getFloat("tamanoFuente", 14f)).coerceIn(10f, 24f)
        inputTamanoFuente.setText(tamanoFuenteActual.toInt().toString())

        familiaFuente = when (prefs.getString("tipoFuente", "jakarta")) {
            "monospace" -> {
                radioMono.isChecked = true
                Typeface.MONOSPACE
            }
            "serif" -> {
                radioSerif.isChecked = true
                Typeface.SERIF
            }
            else -> {
                radioSans.isChecked = true
                fuenteJakartaRegular
            }
        }

        if (prefs.getString("tipoReloj", "digital") == "analogico") {
            radioRelojAnalogico.isChecked = true
        } else {
            radioRelojDigital.isChecked = true
        }

        when (prefs.getString("appIdioma", "sistema")) {
            "es" -> radioIdiomaEs.isChecked = true
            "en" -> radioIdiomaEn.isChecked = true
            "pt" -> radioIdiomaPt.isChecked = true
            "de" -> radioIdiomaDe.isChecked = true
            "fr" -> radioIdiomaFr.isChecked = true
            else -> radioIdiomaSistema.isChecked = true
        }

        checkBuscarEnTodas.isChecked = prefs.getBoolean("buscarEnTodas", false)

        val favoritasGuardadas = prefs.getStringSet("appsFavoritas", setOf()) ?: setOf()
        val pantallaGuardadas = prefs.getStringSet("appsPantalla", setOf()) ?: setOf()

        contenedorFavoritas.removeAllViews()
        contenedorAppsPantalla.removeAllViews()
        checksFavoritas.clear()
        checksPantalla.clear()

        for (nombreApp in listaNombresApps) {
            val cbFav = CheckBox(this).apply {
                text = nombreApp
                setTextColor(Color.WHITE)
                textSize = tamanoFuenteActual
                setTypeface(familiaFuente, Typeface.NORMAL)
                isChecked = favoritasGuardadas.contains(nombreApp)
            }
            cbFav.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked && checksFavoritas.count { it.isChecked } > 5) {
                    cbFav.isChecked = false
                    Toast.makeText(this@ConfigActivity, getString(R.string.cfg_toast_max_favoritas), Toast.LENGTH_SHORT).show()
                }
            }
            contenedorFavoritas.addView(cbFav)
            checksFavoritas.add(cbFav)

            val cbPantalla = CheckBox(this).apply {
                text = nombreApp
                setTextColor(Color.WHITE)
                textSize = tamanoFuenteActual
                setTypeface(familiaFuente, Typeface.NORMAL)
                isChecked = pantallaGuardadas.contains(nombreApp)
            }
            contenedorAppsPantalla.addView(cbPantalla)
            checksPantalla.add(cbPantalla)
        }

        actualizarBotonesYVistaPrevia()
    }

    private fun aplicarColoresYTipografia(hexFondo: String, hexTexto: String) {
        try {
            val colorFondoParsed = Color.parseColor(hexFondo)
            val colorBase = Color.parseColor(hexTexto)
            val colorBordeTenue = Color.argb(80, Color.red(colorBase), Color.green(colorBase), Color.blue(colorBase))
            val tinteStateList = ColorStateList.valueOf(colorBase)

            rootLayoutConfig.setBackgroundColor(colorFondoParsed)
            barraGuardarFija.setBackgroundColor(colorFondoParsed)

            val drawableComponente = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(colorFondoParsed)
                setStroke(2, colorBordeTenue)
            }

            btnRegresarTop.setTextColor(colorBase)
            btnRegresarTop.setTypeface(familiaFuente, Typeface.NORMAL)
            btnRegresarTop.textSize = tamanoFuenteActual

            txtTituloConfig.setTextColor(colorBase)
            txtTituloConfig.setTypeface(familiaFuente, Typeface.NORMAL)
            txtTituloConfig.textSize = tamanoFuenteActual + 2f

            for (header in headersAcordeon) {
                header.background = drawableComponente.constantState?.newDrawable()
                header.setTextColor(colorBase)
                header.setTypeface(familiaFuente, Typeface.NORMAL)
                header.textSize = tamanoFuenteActual + 1f
            }

            for (content in contentsAcordeon) {
                content.background = drawableComponente.constantState?.newDrawable()
            }

            for (edit in editsCampos) {
                edit.background = drawableComponente.constantState?.newDrawable()
                edit.setTextColor(colorBase)
                edit.setTypeface(familiaFuente, Typeface.NORMAL)
                edit.textSize = tamanoFuenteActual
            }

            val botonesAccion = listOf(btnElegirImagen, btnQuitarImagen, btnSeleccionarLauncher, btnGuardar)
            for (btn in botonesAccion) {
                btn.background = drawableComponente.constantState?.newDrawable()
                btn.setTextColor(colorBase)
                btn.setTypeface(familiaFuente, Typeface.NORMAL)
                btn.textSize = tamanoFuenteActual
            }
            btnSeleccionarLauncher.gravity = Gravity.START or Gravity.CENTER_VERTICAL

            val radios = listOf(
                radioFondoSolido, radioFondoImagen, radioFondoDegradado,
                radioIconoOcultar, radioIconoOriginal, radioIconoCoreScreen, radioIconoAndroid,
                radioModoLista, radioModoSoloIconos, radioModoSoloIconosSinTexto,
                radioSans, radioMono, radioSerif,
                radioRelojDigital, radioRelojAnalogico,
                radioIdiomaSistema, radioIdiomaEs, radioIdiomaEn, radioIdiomaPt, radioIdiomaDe, radioIdiomaFr
            )
            for (rb in radios) {
                rb.buttonTintList = tinteStateList
                rb.setTextColor(colorBase)
                rb.setTypeface(familiaFuente, Typeface.NORMAL)
                rb.textSize = tamanoFuenteActual
            }

            val checks = listOf(checkBuscarEnTodas, checkUsarFondoIcono) + checksFavoritas + checksPantalla
            for (cb in checks) {
                cb.buttonTintList = tinteStateList
                cb.setTextColor(colorBase)
                cb.setTypeface(familiaFuente, Typeface.NORMAL)
                cb.textSize = tamanoFuenteActual
            }
        } catch (_: Exception) {
        }
    }

    private fun guardarConfiguracion() {
        val cFondo = colorFondoSeleccionado.trim().uppercase()
        val cTexto = colorTextoSeleccionado.trim().uppercase()
        val cWidget = colorWidgetSeleccionado.trim().uppercase()
        val cFondoIcono = colorFondoIconoSeleccionado.trim().uppercase()
        val cTextoIcono = colorTextoIconoSeleccionado.trim().uppercase()

        if (!validarColor(cFondo) || !validarColor(cTexto) || !validarColor(cWidget) ||
            !validarColor(cFondoIcono) || !validarColor(cTextoIcono)
        ) {
            Toast.makeText(this, getString(R.string.cfg_toast_error_color), Toast.LENGTH_LONG).show()
            return
        }

        val tamFav = inputTamanoIconoFavorito.text.toString().trim().toIntOrNull()
        val tamVis = inputTamanoIconoVisibles.text.toString().trim().toIntOrNull()
        val columnas = inputColumnasCuadricula.text.toString().trim().toIntOrNull()
        val radioIcono = inputRadioFondoIcono.text.toString().trim().toIntOrNull()

        if (tamFav == null || tamVis == null || columnas == null || radioIcono == null ||
            tamFav !in 24..160 || tamVis !in 16..120 || columnas !in 2..6 || radioIcono !in 0..32
        ) {
            Toast.makeText(this, getString(R.string.cfg_toast_error_tamano_icono), Toast.LENGTH_SHORT).show()
            return
        }

        val tipoFondo = when {
            radioFondoImagen.isChecked -> "imagen"
            radioFondoDegradado.isChecked -> "degradado"
            else -> "solido"
        }

        val listaGrad = mutableListOf(colorGrad1.trim().uppercase(), colorGrad2.trim().uppercase())
        colorGrad3?.let { g3 ->
            if (validarColor(g3)) {
                listaGrad.add(g3.trim().uppercase())
            }
        }

        val tamano = (inputTamanoFuente.text.toString().toFloatOrNull() ?: 14f).coerceIn(10f, 24f)

        val estiloIconos = when {
            radioIconoOcultar.isChecked -> "ocultar"
            radioIconoOriginal.isChecked -> "original"
            radioIconoAndroid.isChecked -> "android"
            else -> "corescreen"
        }

        val modoVistaApps = when {
            radioModoSoloIconos.isChecked -> "solo_iconos"
            radioModoSoloIconosSinTexto.isChecked -> "solo_iconos_sin_texto"
            else -> "lista"
        }

        val prefs = getSharedPreferences("ShellScreenPrefs", Context.MODE_PRIVATE).edit()
        prefs.putString("colorFondo", cFondo)
        prefs.putString("colorTexto", cTexto)
        prefs.putString("colorWidget", cWidget)
        prefs.putString("estiloIconos", estiloIconos)
        prefs.putInt("tamanoIconoFavorito", tamFav)
        prefs.putInt("tamanoIconoVisibles", tamVis)
        prefs.putString("modoVistaApps", modoVistaApps)
        prefs.putInt("columnasCuadricula", columnas)
        prefs.putBoolean("usarFondoIcono", checkUsarFondoIcono.isChecked)
        prefs.putString("colorFondoIcono", cFondoIcono)
        prefs.putInt("radioFondoIcono", radioIcono)
        prefs.putString("colorTextoIcono", cTextoIcono)
        prefs.putString("tipoFondo", tipoFondo)
        prefs.putString("rutaImagenFondo", rutaImagenFondoActual)
        prefs.putInt("oscurecerImagen", seekOscurecerImagen.progress.coerceIn(0, 90))
        prefs.putString("coloresDegradado", listaGrad.joinToString(", "))
        prefs.putFloat("tamanoFuente", tamano)

        val fuente = when {
            radioMono.isChecked -> "monospace"
            radioSerif.isChecked -> "serif"
            else -> "jakarta"
        }
        prefs.putString("tipoFuente", fuente)

        val tipoReloj = if (radioRelojAnalogico.isChecked) "analogico" else "digital"
        prefs.putString("tipoReloj", tipoReloj)

        val codigoIdioma = when {
            radioIdiomaEs.isChecked -> "es"
            radioIdiomaEn.isChecked -> "en"
            radioIdiomaPt.isChecked -> "pt"
            radioIdiomaDe.isChecked -> "de"
            radioIdiomaFr.isChecked -> "fr"
            else -> "sistema"
        }
        prefs.putString("appIdioma", codigoIdioma)

        if (codigoIdioma == "sistema") {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(codigoIdioma))
        }

        prefs.putBoolean("buscarEnTodas", checkBuscarEnTodas.isChecked)

        val favs = checksFavoritas.filter { it.isChecked }.map { it.text.toString() }.take(5).toSet()
        prefs.putStringSet("appsFavoritas", favs)

        val pantalla = checksPantalla.filter { it.isChecked }.map { it.text.toString() }.toSet()
        prefs.putStringSet("appsPantalla", pantalla)

        prefs.apply()
        Toast.makeText(this, getString(R.string.cfg_toast_aplicado), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun validarColor(colorStr: String): Boolean {
        return try {
            Color.parseColor(colorStr)
            true
        } catch (_: Exception) {
            false
        }
    }
}