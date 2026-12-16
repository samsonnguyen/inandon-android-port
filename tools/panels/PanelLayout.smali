.class public final Lorg/inandon/ui/PanelLayout;
.super Ljava/lang/Object;


# direct methods
.method private constructor <init>()V
    .registers 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static control(Landroid/widget/PopupWindow;Landroid/view/View;)V
    .registers 16

    invoke-virtual {p0}, Landroid/widget/PopupWindow;->getContentView()Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/view/ViewGroup;

    instance-of v1, v0, Landroid/widget/FrameLayout;

    if-eqz v1, :cond_b

    return-void

    :cond_b
    new-instance v1, Landroid/graphics/Rect;

    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {p1, v1}, Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V

    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    move-result v2

    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    move-result v3

    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    move-result v2

    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    move-result p1

    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    move-result v1

    invoke-static {p1, v1}, Ljava/lang/Math;->min(II)I

    move-result p1

    if-lez v2, :cond_139

    if-lez p1, :cond_139

    int-to-float v1, v2

    const v2, 0x3f7851ec    # 0.97f

    mul-float/2addr v1, v2

    const v2, 0x44ac8000    # 1380.0f

    div-float/2addr v1, v2

    int-to-float p1, p1

    const v3, 0x3f733333    # 0.95f

    mul-float/2addr p1, v3

    const/high16 v3, 0x442f0000    # 700.0f

    div-float/2addr p1, v3

    invoke-static {v1, p1}, Ljava/lang/Math;->min(FF)F

    move-result p1

    const/4 v1, 0x0

    move v4, v1

    :goto_46
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v5

    const/16 v6, 0x1e

    if-ge v4, v5, :cond_a0

    invoke-virtual {v0, v4}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v5

    instance-of v7, v5, Landroid/widget/TextView;

    if-eqz v7, :cond_9d

    invoke-virtual {v5}, Landroid/view/View;->getId()I

    move-result v7

    const v8, 0x7f070088

    if-eq v7, v8, :cond_9d

    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v8

    const v9, 0x7f0700a8

    if-ne v7, v9, :cond_6c

    const/16 v10, 0x502

    iput v10, v8, Landroid/view/ViewGroup$LayoutParams;->width:I

    :cond_6c
    const v10, 0x7f07008a

    const v11, 0x7f0700a3

    if-eq v7, v11, :cond_76

    if-ne v7, v10, :cond_8a

    :cond_76
    move-object v12, v8

    check-cast v12, Landroid/view/ViewGroup$MarginLayoutParams;

    if-ne v7, v11, :cond_7e

    const/16 v13, 0xf0

    goto :goto_80

    :cond_7e
    const/16 v13, 0x393

    :goto_80
    iput v13, v12, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    move-object v12, v5

    check-cast v12, Landroid/widget/TextView;

    const/16 v13, 0x11

    invoke-virtual {v12, v13}, Landroid/widget/TextView;->setGravity(I)V

    :cond_8a
    if-ne v7, v9, :cond_8f

    const/16 v6, 0x28

    goto :goto_95

    :cond_8f
    if-eq v7, v10, :cond_95

    if-eq v7, v11, :cond_95

    const/16 v6, 0x1c

    :cond_95
    :goto_95
    check-cast v5, Landroid/widget/TextView;

    iget v7, v8, Landroid/view/ViewGroup$LayoutParams;->width:I

    int-to-float v6, v6

    invoke-static {v5, v7, v6}, Lorg/inandon/ui/PanelLayout;->fit(Landroid/widget/TextView;IF)V

    :cond_9d
    add-int/lit8 v4, v4, 0x1

    goto :goto_46

    :cond_a0
    const v4, 0x7f070089

    invoke-virtual {v0, v4}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    move-result-object v4

    check-cast v4, Landroid/widget/RadioGroup;

    move v5, v1

    :goto_aa
    invoke-virtual {v4}, Landroid/widget/RadioGroup;->getChildCount()I

    move-result v7

    if-ge v5, v7, :cond_fd

    invoke-virtual {v4, v5}, Landroid/widget/RadioGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v7

    instance-of v8, v7, Landroid/widget/RadioButton;

    invoke-virtual {v7}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v9

    check-cast v9, Landroid/widget/RadioGroup$LayoutParams;

    const/16 v10, 0x6e

    if-eqz v8, :cond_c2

    move v11, v10

    goto :goto_c4

    :cond_c2
    const/16 v11, 0x96

    :goto_c4
    iput v11, v9, Landroid/widget/RadioGroup$LayoutParams;->width:I

    if-nez v8, :cond_ca

    const/16 v10, 0x32

    :cond_ca
    iput v10, v9, Landroid/widget/RadioGroup$LayoutParams;->height:I

    div-int/lit8 v10, v5, 0x4

    div-int/lit8 v11, v5, 0x2

    rem-int/lit8 v11, v11, 0x2

    mul-int/lit16 v12, v10, 0x96

    if-eqz v8, :cond_d9

    const/16 v13, 0x14

    goto :goto_da

    :cond_d9
    move v13, v1

    :goto_da
    add-int/2addr v12, v13

    iput v12, v9, Landroid/widget/RadioGroup$LayoutParams;->leftMargin:I

    if-eqz v8, :cond_e6

    const/4 v12, 0x1

    if-ne v11, v12, :cond_e4

    move v10, v6

    goto :goto_ea

    :cond_e4
    if-nez v10, :cond_e8

    :cond_e6
    move v10, v1

    goto :goto_ea

    :cond_e8
    const/16 v10, -0x15e

    :goto_ea
    iput v10, v9, Landroid/widget/RadioGroup$LayoutParams;->topMargin:I

    invoke-virtual {v7, v9}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    if-nez v8, :cond_fa

    check-cast v7, Landroid/widget/TextView;

    iget v8, v9, Landroid/widget/RadioGroup$LayoutParams;->width:I

    const/high16 v9, 0x41e00000    # 28.0f

    invoke-static {v7, v8, v9}, Lorg/inandon/ui/PanelLayout;->fit(Landroid/widget/TextView;IF)V

    :cond_fa
    add-int/lit8 v5, v5, 0x1

    goto :goto_aa

    :cond_fd
    new-instance v1, Landroid/widget/FrameLayout;

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    move-result-object v4

    invoke-direct {v1, v4}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    new-instance v4, Landroid/widget/FrameLayout$LayoutParams;

    const/16 v5, 0x2bc

    const/16 v6, 0x33

    const/16 v7, 0x564

    invoke-direct {v4, v7, v5, v6}, Landroid/widget/FrameLayout$LayoutParams;-><init>(III)V

    invoke-virtual {v1, v0, v4}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/4 v4, 0x0

    invoke-virtual {v0, v4}, Landroid/view/ViewGroup;->setPivotX(F)V

    invoke-virtual {v0, v4}, Landroid/view/ViewGroup;->setPivotY(F)V

    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->setScaleX(F)V

    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->setScaleY(F)V

    invoke-virtual {p0, v1}, Landroid/widget/PopupWindow;->setContentView(Landroid/view/View;)V

    mul-float/2addr v2, p1

    float-to-double v0, v2

    invoke-static {v0, v1}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v0

    double-to-int v0, v0

    invoke-virtual {p0, v0}, Landroid/widget/PopupWindow;->setWidth(I)V

    mul-float/2addr p1, v3

    float-to-double v0, p1

    invoke-static {v0, v1}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v0

    double-to-int p1, v0

    invoke-virtual {p0, p1}, Landroid/widget/PopupWindow;->setHeight(I)V

    return-void

    :cond_139
    return-void
.end method

.method private static fit(Landroid/widget/TextView;IF)V
    .registers 7

    invoke-virtual {p0}, Landroid/widget/TextView;->setSingleLine()V

    const/4 v0, 0x0

    invoke-virtual {p0, v0, p2}, Landroid/widget/TextView;->setTextSize(IF)V

    invoke-virtual {p0}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    move-result-object v1

    invoke-virtual {p0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    move-result-object v2

    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/text/TextPaint;->measureText(Ljava/lang/String;)F

    move-result v1

    add-int/lit8 v2, p1, -0x6

    int-to-float v2, v2

    cmpl-float v3, v1, v2

    if-lez v3, :cond_26

    const/4 v3, 0x6

    if-le p1, v3, :cond_26

    mul-float/2addr p2, v2

    div-float/2addr p2, v1

    invoke-virtual {p0, v0, p2}, Landroid/widget/TextView;->setTextSize(IF)V

    :cond_26
    return-void
.end method

.method public static service(Landroid/widget/PopupWindow;)V
    .registers 6

    invoke-virtual {p0}, Landroid/widget/PopupWindow;->getContentView()Landroid/view/View;

    move-result-object p0

    const v0, 0x7f070364

    :goto_7
    const v1, 0x7f070374

    if-gt v0, v1, :cond_40

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v1

    check-cast v1, Landroid/widget/TextView;

    if-eqz v1, :cond_3d

    invoke-virtual {v1}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v2

    iget v3, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    if-lez v3, :cond_3d

    iget v3, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    div-int/lit8 v3, v3, 0x3

    invoke-virtual {v1}, Landroid/widget/TextView;->getLineHeight()I

    move-result v4

    add-int/lit8 v4, v4, 0x2

    invoke-static {v3, v4}, Ljava/lang/Math;->max(II)I

    move-result v3

    iput v3, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    const/16 v3, 0x11

    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setGravity(I)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    iget v2, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    invoke-virtual {v1}, Landroid/widget/TextView;->getTextSize()F

    move-result v3

    invoke-static {v1, v2, v3}, Lorg/inandon/ui/PanelLayout;->fit(Landroid/widget/TextView;IF)V

    :cond_3d
    add-int/lit8 v0, v0, 0x2

    goto :goto_7

    :cond_40
    return-void
.end method
