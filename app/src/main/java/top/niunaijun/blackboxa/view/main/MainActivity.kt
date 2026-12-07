package top.niunaijun.blackboxa.view.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.edit
import androidx.viewpager2.widget.ViewPager2
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.input.input
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.app.App
import top.niunaijun.blackboxa.app.AppManager
import top.niunaijun.blackboxa.databinding.ActivityMainBinding
import top.niunaijun.blackboxa.util.Resolution
import top.niunaijun.blackboxa.util.inflate
import top.niunaijun.blackboxa.view.apps.AppsFragment
import top.niunaijun.blackboxa.view.base.LoadingActivity
import top.niunaijun.blackboxa.view.fake.FakeManagerActivity
import top.niunaijun.blackboxa.view.list.ListActivity
import top.niunaijun.blackboxa.view.setting.SettingActivity


class MainActivity : LoadingActivity() {

    private val viewBinding: ActivityMainBinding by inflate()

    private lateinit var mViewPagerAdapter: ViewPagerAdapter

    private val fragmentList = mutableListOf<AppsFragment>()

    private var currentUser = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(viewBinding.root)
        initToolbar(viewBinding.toolbarLayout.toolbar, R.string.app_name)
        initViewPager()
        initFab()
        initToolbarSubTitle()
    }

    private fun initToolbarSubTitle() {
        updateUserRemark(currentUser)
        //hack code
        viewBinding.toolbarLayout.toolbar.getChildAt(1)?.setOnClickListener {
            MaterialDialog(this).show {
                title(res = R.string.userRemark)
                input(
                    hintRes = R.string.userRemark,
                    prefill = viewBinding.toolbarLayout.toolbar.subtitle
                ) { _, input ->
                    AppManager.mRemarkSharedPreferences.edit {
                        putString("Remark$currentUser", input.toString())
                        viewBinding.toolbarLayout.toolbar.subtitle = input
                    }
                }
                positiveButton(res = R.string.done)
                negativeButton(res = R.string.cancel)
            }
        }
    }

    private fun initViewPager() {

        refreshUserPages()
        currentUser = fragmentList.first().userID

        mViewPagerAdapter = ViewPagerAdapter(this)
        mViewPagerAdapter.replaceData(fragmentList)
        viewBinding.viewPager.adapter = mViewPagerAdapter
        viewBinding.dotsIndicator.setViewPager2(viewBinding.viewPager)
        viewBinding.viewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentUser = fragmentList.getOrNull(position)?.userID ?: return
                updateUserRemark(currentUser)
                showFloatButton(true)
            }
        })

    }

    private fun initFab() {
        viewBinding.fab.setOnClickListener {
            val userId = fragmentList.getOrNull(viewBinding.viewPager.currentItem)?.userID ?: return@setOnClickListener
            val intent = Intent(this, ListActivity::class.java)
            intent.putExtra("userID", userId)
            apkPathResult.launch(intent)
        }
    }

    fun showFloatButton(show: Boolean) {
        val tranY: Float = Resolution.convertDpToPixel(120F, App.getContext())
        val time = 200L
        if (show) {
            viewBinding.fab.animate().translationY(0f).alpha(1f).setDuration(time)
                .start()
        } else {
            viewBinding.fab.animate().translationY(tranY).alpha(0f).setDuration(time)
                .start()
        }
    }

    private fun refreshUserPages() {
        val ids = BlackBoxCore.get().users.map { it.id }.filter { it >= 0 }.distinct().sorted()
        val nextId = (ids.lastOrNull() ?: -1) + 1
        fragmentList.clear()
        (ids + nextId).forEach { fragmentList.add(AppsFragment.newInstance(it)) }
    }

    fun scanUser() {
        val previous = currentUser
        refreshUserPages()
        mViewPagerAdapter.replaceData(fragmentList)
        val index = fragmentList.indexOfFirst { it.userID == previous }
        viewBinding.viewPager.setCurrentItem(if (index >= 0) index else 0, false)
        currentUser = fragmentList[viewBinding.viewPager.currentItem].userID
        updateUserRemark(currentUser)
    }

    private fun updateUserRemark(userId: Int) {
        var remark = AppManager.mRemarkSharedPreferences.getString("Remark$userId", "User $userId")
        if (remark.isNullOrEmpty()) {
            remark = "User $userId"
        }

        viewBinding.toolbarLayout.toolbar.subtitle = remark
    }

    private val apkPathResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                it.data?.let { data ->
                    val userId = data.getIntExtra("userID", 0)
                    val source = data.getStringExtra("source")
                    if (source != null) {
                        val target = supportFragmentManager.findFragmentByTag("f${userId}") as? AppsFragment
                        if (target != null && target.isAdded) {
                            target.installApk(source)
                        } else {
                            android.widget.Toast.makeText(this, "User page unavailable; select the user and retry.", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                }

            }
        }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        menu?.add(0, TEST_IDENTITY_MENU, 0, "Hồ sơ nhận dạng thử nghiệm")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        when (item?.itemId) {
            TEST_IDENTITY_MENU -> showTestIdentity()
            R.id.main_git -> {
                val intent =
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/lenonard/BlackBox-upgrade"))
                startActivity(intent)
            }

            R.id.main_setting -> {
                SettingActivity.start(this)
            }

            R.id.main_tg -> {
                val intent =
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/fvblackbox"))
                startActivity(intent)
            }

            R.id.fake_location -> {
//                toast("Still Developing")
                val intent = Intent(this, FakeManagerActivity::class.java)
                intent.putExtra("userID", currentUser)
                startActivity(intent)
            }
        }

        return true
    }

    private fun showTestIdentity() {
        val user = currentUser
        val manager = top.niunaijun.blackbox.fake.frameworks.BUserManager.get()
        if (BlackBoxCore.get().users.none { it.id == user }) {
            android.widget.Toast.makeText(this, "Cài một ứng dụng vào User trước.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val saved = manager.getTestIdentity(user)
        val fields = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 16)
        }
        fun field(hintText: String, index: Int): android.widget.EditText =
            android.widget.EditText(this).apply {
                hint = hintText
                setSingleLine(true)
                setText(saved?.getOrNull(index) ?: "")
                fields.addView(this)
            }
        val pkg = field("Package ứng dụng kiểm thử", 0)
        val imei = field("IMEI mô phỏng (15 chữ số)", 1)
        imei.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        val serial = field("Serial mô phỏng", 2)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Nhận dạng thử nghiệm — User $user")
            .setMessage("Chỉ áp dụng cho package kiểm thử được chỉ định. Không đổi IMEI phần cứng. Khởi động lại ứng dụng sau khi lưu.")
            .setView(fields)
            .setNegativeButton("Hủy", null)
            .setNeutralButton("Xóa hồ sơ", null)
            .setPositiveButton("Lưu", null)
            .create()
        dialog.setOnShowListener {
            fun save(packageName: String, imeiValue: String, serialValue: String) {
                if (manager.setTestIdentity(user, packageName, imeiValue, serialValue)) {
                    android.widget.Toast.makeText(this, "Đã lưu hồ sơ User $user", android.widget.Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    android.widget.Toast.makeText(this, "Không lưu được. Kiểm tra package và định dạng.", android.widget.Toast.LENGTH_LONG).show()
                }
            }
            dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                save(pkg.text.toString().trim(), imei.text.toString().trim(), serial.text.toString().trim())
            }
            dialog.getButton(android.content.DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
                save("", "", "")
            }
        }
        dialog.show()
    }

    companion object {
        private const val TEST_IDENTITY_MENU = 0x42424944
        fun start(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            context.startActivity(intent)
        }
    }

}
