package com.meowmurmur.kursach.ui.about

import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.View
import androidx.fragment.app.Fragment
import com.meowmurmur.kursach.R
import com.meowmurmur.kursach.databinding.FragmentAboutBinding

class AboutFragment : Fragment(R.layout.fragment_about) {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAboutBinding.bind(view)
        binding.openMeteoUrlText.movementMethod = LinkMovementMethod.getInstance()
        binding.apiNinjasUrlText.movementMethod = LinkMovementMethod.getInstance()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
