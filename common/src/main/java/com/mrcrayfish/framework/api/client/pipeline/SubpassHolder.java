package com.mrcrayfish.framework.api.client.pipeline;

import com.mojang.renderpearl.api.pipeline.RenderPassLayout;

public interface SubpassHolder
{
    RenderPassLayout.Subpass subpass();
}
