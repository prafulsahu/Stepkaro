package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.setPadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.CardPlanNewDesignBinding
import com.socialsellers.stepkaro.databinding.DrawerPlanDetailsBinding
import com.socialsellers.stepkaro.databinding.ItemPlanFeatureBinding
import com.socialsellers.stepkaro.models.plan.PlanAttributes
import com.socialsellers.stepkaro.utils.HorizontalDividerItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import kotlin.reflect.KFunction1

class NewDesignPlansAdapter(
    val data: List<PlanAttributes>, val context: Context, val action: KFunction1<String, Unit>
) : RecyclerView.Adapter<NewDesignPlansAdapter.NewDesignPlanViewHolder>() {
    class NewDesignPlanViewHolder(val binding: CardPlanNewDesignBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewDesignPlanViewHolder {
        val bind =
            CardPlanNewDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NewDesignPlanViewHolder(bind)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: NewDesignPlanViewHolder, position: Int) {
        data[position]?.let { plan ->
            holder.binding.apply {
                name.text = plan.name
                duration.text = MyUtils.durationFormatter(plan.validity)
                plan.price?.let { cost.text = MyUtils.moneyFormatter(it) }
                buyButton.setOnClickListener {
                    action.invoke(plan.id.toString())
                }
                val bottomSheetDialog = BottomSheetDialog(context).apply {
                    DrawerPlanDetailsBinding.inflate(LayoutInflater.from(context)).apply {
                        setContentView(root)
                        plan.thumbnail?.data?.attributes?.url?.let{ url->
                            Picasso.get()
                                .load(url.addImageBaseUrl())
                                .into(image)
                        }
                        featuresRv.apply {
                            layoutManager =
                                LinearLayoutManager(
                                    context, LinearLayoutManager.VERTICAL, false
                                )
                            adapter = (FeaturesAdapter(plan, null))
                            clearItemDecorations()
                            addItemDecoration(
                                HorizontalDividerItemDecoration(
                                    context,
                                    R.color.divider, R.dimen.divider_height,
                                    showAtTop = true, showAtBottom = true
                                )
                            )
                        }
                    }
                }
                info.setOnClickListener {
                    bottomSheetDialog.show()
                }

            }
        }
    }
}

class FeaturesAdapter(val plan: PlanAttributes, private val paddingDimen:  Int?) :
    RecyclerView.Adapter<FeaturesAdapter.PlanFeaturesViewHolder>() {
    class PlanFeaturesViewHolder(val binding: ItemPlanFeatureBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanFeaturesViewHolder {
        val binding = ItemPlanFeatureBinding.inflate(LayoutInflater.from(parent.context))
        paddingDimen?.let{
            binding.container.setPadding(parent.context.resources.getDimensionPixelSize(paddingDimen))
        }
        return PlanFeaturesViewHolder(binding)
    }

    override fun getItemCount(): Int = 3

    override fun onBindViewHolder(holder: PlanFeaturesViewHolder, position: Int) {
        when (position) {
            0 -> {
                holder.binding.feature.text = "Cash on Delivery Orders"
                val codAllowed = plan.cod_allowed
                holder.binding.ok.setImageResource(
                    if (codAllowed) R.drawable.tick_green
                    else R.drawable.cross_red
                )
            }

            1 -> {
                holder.binding.feature.text = "Pre paid orders"
                val codAllowed = plan.prepaid_allowed
                holder.binding.ok.setImageResource(
                    if (codAllowed) R.drawable.tick_green
                    else R.drawable.cross_red
                )
            }

            2 -> {
                holder.binding.feature.text = "Premium Pricing"
                val codAllowed = plan.premium_pricing
                holder.binding.ok.setImageResource(
                    if (codAllowed) R.drawable.tick_green
                    else R.drawable.cross_red
                )
            }

            else -> ""
        }
    }

}
