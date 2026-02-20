package kg.musabaev

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import java.awt.BorderLayout
import java.awt.Rectangle
import java.beans.PropertyChangeListener
import java.beans.PropertyChangeSupport
import javax.swing.*

//https://github.com/Kotlin/kotlinx.coroutines/blob/master/ui/kotlinx-coroutines-swing/test/examples/SwingExampleApp.kt#L36
//https://github.com/Kotlin/kotlinx.coroutines/blob/master/ui/coroutines-guide-ui.md
val uiScope = CoroutineScope(Dispatchers.Swing)

class Worker {

    private val changes = PropertyChangeSupport(this)

    fun addListener(listener: PropertyChangeListener) {
        changes.addPropertyChangeListener(listener)
    }

    suspend fun send1Async(): Int {
        println(Thread.currentThread().name)
        delay(1000)
        return 50
    }

    suspend fun send2Async(): Int {
        println(Thread.currentThread().name)
        delay(2000)
        return 100
    }

    suspend fun getData() {
        val v1 = send1Async()
        changes.firePropertyChange("progress", 0, v1)
        val v2 = send2Async()
        changes.firePropertyChange("progress", v1, v2)
    }
}

fun gui() {

    val worker = Worker()

    JFrame("Великий и ужасный Swing").apply {
        defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        layout = BorderLayout()
        bounds = Rectangle(300, 300)
        setLocationRelativeTo(null)

        val button = JButton("Click me")
        button.addActionListener {
            uiScope.launch { worker.getData() }
        }

        val progressBar = JProgressBar(0, 100)
        worker.addListener { event ->
            val value = event.newValue as Int
            progressBar.value = value
        }

        val panel = JPanel()

        panel.add(JTextField("Hello Swing!", 10))
        panel.add(button)
        panel.add(progressBar)

        add(panel, BorderLayout.CENTER)

        isVisible = true
    }
}

fun main() {
    SwingUtilities.invokeLater(::gui)
}
