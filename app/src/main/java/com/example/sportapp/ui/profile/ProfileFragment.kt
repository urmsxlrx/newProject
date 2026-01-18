package com.example.sportapp.ui.profile

import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.sportapp.AuthenticationManager
import com.example.sportapp.R
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.databinding.FragmentProfileBinding
import com.example.sportapp.ui.authentication.LoginActivity
import java.io.IOException

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ProfileViewModel
    private var userId: Int = 0
    private var photoUri: Uri? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        val auth = AuthenticationManager(requireContext())
        userId = auth.getCurrentUserId().toInt()

        val db = SportDatabase.getInstance(requireContext())
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        viewModel.init(db, userId)

        setupObservers()
        setupListeners()
        setupExitButton()

        return binding.root
    }

    private fun setupObservers() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            binding.name.text = user.login
            binding.numbeCalories.text = "${user.dailyCalorieGoal}кк"

            user.photoUri?.let { loadCircularImage(binding.photo, Uri.parse(it)) }
        }
    }

    private fun setupExitButton() {
        binding.btnexit.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти из аккаунта?")
                .setPositiveButton("Да") { _, _ ->
                    AuthenticationManager(requireContext()).logout()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    private fun setupListeners() {
        binding.photo.setOnClickListener { showPhotoDialog() }
        binding.edditKk.setOnClickListener { showEditGoalDialog() }
    }

    private fun showEditGoalDialog() {
        val currentGoal = viewModel.user.value?.dailyCalorieGoal ?: return
        val dialogView = layoutInflater.inflate(R.layout.item_eddit_kk, null)
        val editText = dialogView.findViewById<EditText>(R.id.editCaloriesGoal)
        editText.setText(currentGoal.toString())

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener {
            editText.text.toString().toIntOrNull()?.let {
                viewModel.saveNewGoal(it)
                dialog.dismiss()
            } ?: Toast.makeText(requireContext(), "Введите число", Toast.LENGTH_SHORT).show()
        }

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showPhotoDialog() {
        val options = arrayOf("Сделать фото", "Выбрать из галереи")
        AlertDialog.Builder(requireContext())
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> pickImageLauncher.launch("image/*")
                }
            }.show()
    }

    private fun openCamera() {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.TITLE, "photo_${System.currentTimeMillis()}")
        }
        photoUri = requireContext().contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )
        takePhotoLauncher.launch(photoUri)
    }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { viewModel.savePhoto(it.toString()) }
        }

    private val takePhotoLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && photoUri != null) viewModel.savePhoto(photoUri.toString())
        }

    private fun loadCircularImage(imageView: android.widget.ImageView, uri: Uri) {
        try {
            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                val bitmap = BitmapFactory.decodeStream(input) ?: return
                val size = minOf(bitmap.width, bitmap.height)
                val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(output)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                val rect = Rect(0, 0, size, size)
                canvas.drawOval(RectF(rect), paint)
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
                val cx = (bitmap.width - size) / 2
                val cy = (bitmap.height - size) / 2
                canvas.drawBitmap(bitmap, Rect(cx, cy, cx + size, cy + size), rect, paint)
                imageView.setImageBitmap(output)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
