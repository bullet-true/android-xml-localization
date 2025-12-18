package com.example.skillbox_hw_quiz

import android.animation.AnimatorInflater
import android.animation.AnimatorSet
import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.skillbox_hw_quiz.databinding.FragmentResultBinding


class ResultFragment : Fragment() {
    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    // создаем параметры анимации для вращения
    private val rotationY = PropertyValuesHolder.ofFloat(
        View.ROTATION_Y,
        0f,
        360f
    )

    // создаем параметры анимации для цвета
    private val textColor = PropertyValuesHolder.ofInt(
        "textColor",
        Color.parseColor("#E64A19"),
        Color.parseColor("#FFEB3B")
    ).apply {
        setEvaluator(ArgbEvaluator())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // задаем анимацию с помощью Property Values Holder
        ObjectAnimator.ofPropertyValuesHolder(
            binding.textTitleResult,
            rotationY,
            textColor
        ).apply {
            duration = 7000
            interpolator = AccelerateDecelerateInterpolator()
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.RESTART
            start()
        }

        // задаем анимацию и запускаем с помощью AnimatorSet
        (AnimatorInflater.loadAnimator(
            requireContext(),
            R.animator.custom_animator_set_button_result
        ) as AnimatorSet).apply {
            setTarget(binding.buttonStartOver)
            start()
        }

        val result = arguments?.getString(KEY_RESULT)
        binding.textResult.text = result

        // можно установить программно, используя navOptions и передать в .navigate()
        val navOptions = NavOptions.Builder()
            .setExitAnim(R.anim.fade_slide_in)
            .setPopExitAnim(R.anim.fade_slide_in)
            .build()

        binding.buttonStartOver.setOnClickListener {
            findNavController().navigate(R.id.action_resultFragment_to_questionFragment)
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.mainFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_RESULT = "result"
    }
}