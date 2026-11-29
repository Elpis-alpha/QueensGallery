-- Data only: the Christmas 2026 catalogue from the owner (her list of 23 Nov 2026, prices and contents as on her flier of 29 Nov). Runs once; the owner edits it from the admin.

INSERT INTO public.qg_product (productcode, productname, productcategory, productblurb, productart)
SELECT v.code, v.name, v.category, v.blurb, v.art FROM (VALUES
    ('christmas-cake', 'Rich Fruity Christmas Cake', 'Cakes',
     'Dark, moist and generously fruited. Baked to order for your Christmas table.', 'cake'),
    ('santa-4-family', 'Santa 4 Family', 'Hampers',
     'Our biggest hamper: a full Christmas pantry with an 8" fruit cake at its heart.', 'hamper'),
    ('santa-4-friends', 'Santa 4 Friends', 'Hampers',
     'A thoughtful gift for friends and colleagues, with a loaf of our Christmas cake.', 'basket')
) AS v(code, name, category, blurb, art)
WHERE NOT EXISTS (SELECT 1 FROM public.qg_product);

INSERT INTO public.qg_product_option (productoptionproductid, productoptioncode, productoptionlabel, productoptionprice, productoptionsortorder)
SELECT p.productid, v.code, v.label, v.price, v.sortorder
FROM (VALUES
    ('christmas-cake', 'loaf', 'Loaf', 10000, 1),
    ('christmas-cake', '6in', '6" round', 20000, 2),
    ('christmas-cake', '8in', '8" round', 28000, 3),
    ('santa-4-family', 'std', 'Hamper', 150000, 1),
    ('santa-4-friends', 'std', 'Hamper', 75000, 1)
) AS v(productcode, code, label, price, sortorder)
JOIN public.qg_product p ON p.productcode = v.productcode
WHERE NOT EXISTS (SELECT 1 FROM public.qg_product_option);

INSERT INTO public.qg_product_content (productcontentproductid, productcontentname, productcontentsortorder)
SELECT p.productid, v.name, v.sortorder
FROM (VALUES
    ('santa-4-family', '8" rich fruity Christmas cake', 1),
    ('santa-4-family', '2L vegetable oil', 2),
    ('santa-4-family', '5kg Golden Sella Basmati rice', 3),
    ('santa-4-family', '3 Golden Penny spaghetti', 4),
    ('santa-4-family', 'Quick oats', 5),
    ('santa-4-family', 'Cornflakes', 6),
    ('santa-4-family', 'Custard', 7),
    ('santa-4-family', 'Peak milk', 8),
    ('santa-4-family', 'Milo', 9),
    ('santa-4-family', 'Blue Band butter', 10),
    ('santa-4-family', 'Honey', 11),
    ('santa-4-family', 'Wine', 12),
    ('santa-4-family', 'Fruit juice', 13),
    ('santa-4-family', '2 Maryland cookies', 14),
    ('santa-4-family', '2 crackers', 15),
    ('santa-4-family', 'Complimentary cards', 16),
    ('santa-4-friends', 'Rich fruity Christmas cake (loaf)', 1),
    ('santa-4-friends', '2kg Golden Sella rice', 2),
    ('santa-4-friends', '2 spaghetti', 3),
    ('santa-4-friends', 'Cornflakes', 4),
    ('santa-4-friends', 'Dano milk', 5),
    ('santa-4-friends', 'Milo', 6),
    ('santa-4-friends', 'Honey', 7),
    ('santa-4-friends', 'Blue Band butter', 8),
    ('santa-4-friends', 'Cookies', 9),
    ('santa-4-friends', 'Pringles', 10),
    ('santa-4-friends', 'Ceres wine', 11),
    ('santa-4-friends', 'Complimentary card', 12)
) AS v(productcode, name, sortorder)
JOIN public.qg_product p ON p.productcode = v.productcode
WHERE NOT EXISTS (SELECT 1 FROM public.qg_product_content);
