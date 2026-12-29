package com.molaplus.auto

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.ItemList
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Template

class MolaCarHomeScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val gridItems = ItemList.Builder()
            .addItem(
                GridItem.Builder()
                    .setTitle("TV")
                    .setText("Canlı kanallar")
                    .setOnClickListener { screenManager.push(MolaCarMediaListScreen(carContext, "TV Kanalları", listOf("Canlı Haber", "Belgesel", "Spor HD"))) }
                    .build()
            )
            .addItem(
                GridItem.Builder()
                    .setTitle("Video")
                    .setText("YouTube")
                    .setOnClickListener { screenManager.push(MolaCarMediaListScreen(carContext, "Video & YouTube", listOf("Yol Müzikleri", "Trend Videolar", "Son İzlenenler"))) }
                    .build()
            )
            .addItem(
                GridItem.Builder()
                    .setTitle("Radyo")
                    .setText("Son dinlenen")
                    .setOnClickListener { screenManager.push(MolaCarMediaListScreen(carContext, "Radyo İstasyonları", listOf("Mola FM", "Slow Türk", "Power FM"))) }
                    .build()
            )
            .addItem(
                GridItem.Builder()
                    .setTitle("Sesli Asistan")
                    .setText("Konuşarak yönet")
                    .setOnClickListener { screenManager.push(MolaCarAssistantScreen(carContext)) }
                    .build()
            )
            .build()

        return GridTemplate.Builder()
            .setTitle("Mola+")
            .setHeaderAction(Action.APP_ICON)
            .setSingleList(gridItems)
            .build()
    }
}

class MolaCarMediaListScreen(
    carContext: CarContext,
    private val screenTitle: String,
    private val items: List<String>
) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val listBuilder = ItemList.Builder()
        items.forEach { title ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(title)
                    .addText("Oynatmak için dokunun")
                    .setOnClickListener { screenManager.pop() }
                    .build()
            )
        }
        return ListTemplate.Builder()
            .setTitle(screenTitle)
            .setHeaderAction(Action.BACK)
            .setSingleList(listBuilder.build())
            .build()
    }
}

class MolaCarAssistantScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        return MessageTemplate.Builder("Dinliyorum... “Bana bir şey öner” veya bir radyo adı söyleyebilirsiniz.")
            .setTitle("Sesli Asistan")
            .setHeaderAction(Action.BACK)
            .addAction(
                Action.Builder()
                    .setTitle("Kapat")
                    .setOnClickListener { screenManager.pop() }
                    .build()
            )
            .build()
    }
}
