package esei.uvigo.taskcontroller

import android.os.Parcel
import android.os.Parcelable

enum class Category : Parcelable {
    PERSONAL,
    WORK,
    SHOPPING,
    OTHER;

    override fun describeContents(): Int = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(ordinal)
    }

    companion object CREATOR : Parcelable.Creator<Category> {
        override fun createFromParcel(parcel: Parcel): Category {
            return entries[parcel.readInt()]
        }

        override fun newArray(size: Int): Array<Category?> = arrayOfNulls(size)

        fun fromOrdinal(ordinal: Int): Category {
            return entries[ordinal]
        }
    }
}