package top.niunaijun.blackboxa.view.main

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import top.niunaijun.blackboxa.view.apps.AppsFragment

/**
 *
 * @Description:
 * @Author: wukaicheng
 * @CreateDate: 2021/4/29 22:00
 */

class ViewPagerAdapter(appCompatActivity: AppCompatActivity) : FragmentStateAdapter(appCompatActivity) {

    private var fragmentList: List<AppsFragment> = emptyList()

    fun replaceData(list: MutableList<AppsFragment>){
        this.fragmentList = list.toList()
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return fragmentList.size
    }

    override fun getItemId(position: Int): Long = fragmentList[position].userID.toLong()

    override fun containsItem(itemId: Long): Boolean =
        fragmentList.any { it.userID.toLong() == itemId }

    override fun createFragment(position: Int): Fragment {
        return fragmentList[position]
    }

}