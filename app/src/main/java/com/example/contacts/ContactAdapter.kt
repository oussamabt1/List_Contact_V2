package com.example.contacts

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

class ContactAdapter(
    private val context: Context,
    private val contacts: List<Contact>
) : BaseAdapter() {

    private class ViewHolder(view: View) {
        val photo: ImageView = view.findViewById(R.id.imgPhoto)
        val nom: TextView = view.findViewById(R.id.txtNomComplet)
        val tel: TextView = view.findViewById(R.id.txtTel)
    }

    override fun getCount() = contacts.size
    override fun getItem(position: Int) = contacts[position]
    override fun getItemId(position: Int) = contacts[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_contact, parent, false)
            .also { it.tag = ViewHolder(it) }
        val holder = view.tag as ViewHolder
        val c = getItem(position)

        holder.nom.text = "${c.nom.uppercase()} ${c.prenom}"
        holder.tel.text = c.telephone
        ImageUtils.show(holder.photo, c.photoPath, 160)
        return view
    }
}
