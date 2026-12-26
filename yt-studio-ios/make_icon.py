from PIL import Image, ImageDraw, ImageFont
im=Image.new('RGB',(1024,1024),(15,15,15)); d=ImageDraw.Draw(im)
d.rounded_rectangle([180,300,844,724],120,fill=(255,0,51))
d.polygon([(460,420),(460,604),(620,512)],fill='white')
try: f=ImageFont.truetype('/System/Library/Fonts/Supplemental/Arial Bold.ttf',90)
except: f=ImageFont.load_default()
d.text((512,800),'MrAarif',font=f,fill='white',anchor='mm')
im.save('YTStudioByMrAarif/Assets.xcassets/AppIcon.appiconset/icon-1024.png')
