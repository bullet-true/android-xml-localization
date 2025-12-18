package com.example.skillbox_hw_quiz

import android.animation.AnimatorInflater
import android.animation.ObjectAnimator
import android.os.Bundle
import android.transition.Slide
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.skillbox_hw_quiz.databinding.FragmentQuestionBinding
import com.example.skillbox_hw_quiz.quiz.QuizStorage
import java.util.Locale


class QuestionFragment : Fragment() {
    private var _binding: FragmentQuestionBinding? = null
    private val binding get() = _binding!!

    private val currentLocale = Locale.getDefault()
    private val quiz = QuizStorage.getQuiz(
        when (currentLocale.language) {
            "ru" -> QuizStorage.Locale.Ru
            "en" -> QuizStorage.Locale.En
            else -> QuizStorage.Locale.En
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // добавляем анимацию с помощью Transition Api программно
        enterTransition = Slide(Gravity.BOTTOM).apply {
            duration = 500
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // добавляем анимацию RadioGroup (изменение прозрачности)
        binding.radioGroupQuestionOne.apply {
            alpha = 0f
            animate().apply {
                alpha(1f)
                duration = 2000
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        }

        binding.radioGroupQuestionTwo.apply {
            alpha = 0f
            animate().apply {
                alpha(1f)
                startDelay = 1000
                duration = 2000
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        }

        binding.radioGroupQuestionThree.apply {
            alpha = 0f
            animate().apply {
                alpha(1f)
                startDelay = 2000
                duration = 2000
                interpolator = AccelerateInterpolator()
                start()
            }
        }

        // добавляем анимацию кнопки Back
        binding.buttonBack.apply {
            alpha = 0f
            scaleX = 0.1f
            scaleY = 0.1f
            animate().apply {
                duration = 2000
                alpha(1f)
                rotation(360f)
                scaleX(1f)
                scaleY(1f)
            }.start()
        }

        // добавляем анимацию кнопки Send через Animator
        (AnimatorInflater.loadAnimator(
            requireContext(),
            R.animator.custom_animator_button_send
        ) as ObjectAnimator).apply {
            target = binding.buttonSend
            start()
        }

        loadQuestions()
        validateSendButton()
        setupRadioGroupListeners()

        binding.buttonBack.setOnClickListener {
            findNavController().navigate(R.id.action_questionFragment_to_mainFragment)
        }

        binding.buttonSend.setOnClickListener {

            val selectedIndexOne = getSelectedRadioButtonIndex(binding.radioGroupQuestionOne)
            val selectedIndexTwo = getSelectedRadioButtonIndex(binding.radioGroupQuestionTwo)
            val selectedIndexThree = getSelectedRadioButtonIndex(binding.radioGroupQuestionThree)
            val listOfIndexes = listOf(selectedIndexOne, selectedIndexTwo, selectedIndexThree)

            val resultText = QuizStorage.answer(quiz, listOfIndexes)

            val action =
                QuestionFragmentDirections.actionQuestionFragmentToResultFragment(resultText)
            findNavController().navigate(action)
        }
    }

    private fun loadQuestions() {
        val questions = quiz.questions

        val questionTextViews = listOf(
            binding.textViewQuestionOne,
            binding.textViewQuestionTwo,
            binding.textViewQuestionThree
        )

        val answerRadioGroups = listOf(
            binding.radioGroupQuestionOne,
            binding.radioGroupQuestionTwo,
            binding.radioGroupQuestionThree
        )

        questions.forEachIndexed { index, question ->
            questionTextViews[index].text = question.question

            val radioButtons = answerRadioGroups[index].children.toList()
            question.answers.forEachIndexed { answerIndex, answerText ->
                (radioButtons[answerIndex] as RadioButton).text = answerText
            }
        }
    }

    private fun setupRadioGroupListeners() {
        val radioGroups = listOf(
            binding.radioGroupQuestionOne,
            binding.radioGroupQuestionTwo,
            binding.radioGroupQuestionThree
        )
        radioGroups.forEach { it.setOnCheckedChangeListener { _, _ -> validateSendButton() } }
    }

    private fun validateSendButton() {
        val radioGroups = listOf(
            binding.radioGroupQuestionOne,
            binding.radioGroupQuestionTwo,
            binding.radioGroupQuestionThree
        )
        binding.buttonSend.isEnabled = radioGroups.all { it.checkedRadioButtonId != -1 }
    }

    private fun getSelectedRadioButtonIndex(radioGroup: RadioGroup): Int {
        val selectedRadioButtonId = radioGroup.checkedRadioButtonId
        if (selectedRadioButtonId != -1) {
            val selectedRadioButton = radioGroup.findViewById<RadioButton>(selectedRadioButtonId)
            return radioGroup.indexOfChild(selectedRadioButton)
        }
        return -1
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}