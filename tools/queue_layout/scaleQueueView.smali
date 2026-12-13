# Android uses negative sizes for MATCH_PARENT and WRAP_CONTENT. Only pixel
# dimensions participate in the stock adapter's screen scaling.
.method private static scaleQueueView(Landroid/view/View;)V
    .locals 3

    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;
    move-result-object v0

    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I
    if-ltz v1, :height
    int-to-float v1, v1
    sget v2, Lcom/ktv/phone/vod/MyApplication;->scaleX:F
    mul-float/2addr v1, v2
    float-to-int v1, v1
    iput v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    :height
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I
    if-ltz v1, :apply
    int-to-float v1, v1
    sget v2, Lcom/ktv/phone/vod/MyApplication;->scaleY:F
    mul-float/2addr v1, v2
    float-to-int v1, v1
    iput v1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    :apply
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V
    return-void
.end method
