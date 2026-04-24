package com.example.shoppinglist

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.unit.dp

data class ShoppingIte(val id:Int,
                       var name:String,
                       var quantity:Int,
                       var edit: Boolean=false)



@Composable
fun ShoppingListApp() {
    val context= LocalContext.current
    var sItems by remember { mutableStateOf(listOf<ShoppingIte>()) }
    var showdialog by remember{ mutableStateOf(false) }
    var itemname by remember {
        mutableStateOf("")
    }
    var quantity by remember {
        mutableStateOf("")
    }



    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = { showdialog=true},
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        {
            Text(text = "Add items")
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            items(sItems) {

                item->
                if (item.edit){
                    shoppinglistedit(item = item, oneditcomplete ={
                        editedname,quantity-> sItems=sItems.map{it.copy(edit = false)}
                        val editedItem=sItems.find{it.id==item.id}
                        editedItem?.let{
                            it.name=editedname
                            it.quantity=quantity
                        }
                    } )
                }else{
                    ShoppingListItem(item = item, edit = {
                        sItems=sItems.map{it.copy(edit = it.id==item.id)}

                    }, onDeleteClick = {
                        sItems=sItems-item
                    })
                }


            }

        }
    }
    if (showdialog){
       AlertDialog(onDismissRequest = { showdialog=false },
           confirmButton = {
                           Row(modifier= Modifier
                               .fillMaxWidth()
                               .padding(8.dp),
                               horizontalArrangement = Arrangement.SpaceBetween) {
                               
                               Button(onClick = {
                                   if(itemname!=""){
                                       val newItem=ShoppingIte(
                                           id=sItems.size+1,
                                           name = itemname,
                                           quantity = quantity.toInt()
                                       )
                                       sItems=sItems+newItem
                                       showdialog=false
                                       itemname=""
                                       quantity=""

                                       Toast.makeText(context,"The Item has been added to the list",Toast.LENGTH_LONG).show()

                                   }


                               }) {
                                   Text("Add Item")
                               }
                               
                               Button(onClick = { showdialog = false }) {
                                   Text(text = "Cancel")
                               }

                           }



                           },
            title = {Text(text = "Add Shopping Items")},
           text = {
               Column {
                   OutlinedTextField(value =itemname ,
                       onValueChange = {itemname=it},
                       singleLine = true,
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(8.dp))
                   OutlinedTextField(value =quantity ,
                       onValueChange = {quantity=it},
                       singleLine = true,
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(8.dp))

                    }
           }
           )

    }
}

@Composable
fun ShoppingListItem(
    item: ShoppingIte,
    edit: ()->Unit,
    onDeleteClick: ()->Unit
){
    Row(modifier = Modifier
        .padding(8.dp)
        .fillMaxWidth()
        .border(
            border = BorderStroke(2.dp, Color(0XFF018786)),
            shape = RoundedCornerShape(20)
        ),
        horizontalArrangement = Arrangement.SpaceBetween
    ){
        Text(text=item.name, modifier = Modifier.padding(12.dp))
        Text("Qty: ${item.quantity}", modifier = Modifier.padding(12.dp))

        Row(modifier=Modifier.padding(8.dp)){
            IconButton(onClick = edit) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")

            }
            IconButton(onClick = onDeleteClick) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete")

            }
        }
    }

}

@Composable
fun shoppinglistedit(item: ShoppingIte,
                     oneditcomplete:(String,Int)->Unit){

    var editedname by remember { mutableStateOf(item.name) }
    var quantity by remember { mutableStateOf(item.quantity.toString())}
    var isEditing by remember{ mutableStateOf(item.edit) }

    Row(modifier= Modifier
        .fillMaxWidth()
        .background(Color.White)
        .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly){

        Column{
            BasicTextField(
                value=editedname,
                onValueChange={editedname=it},
                singleLine = true,
                modifier= Modifier
                    .wrapContentSize()
                    .padding(8.dp)
            )
            BasicTextField(
                value=quantity,
                onValueChange={quantity=it},
                singleLine = true,
                modifier= Modifier
                    .wrapContentSize()
                    .padding(8.dp)
            )
        }
        Button(onClick = { isEditing=false
        oneditcomplete(editedname,quantity.toIntOrNull()?:1)}) {
            Text(text = "Save")
        }
    }


}

