import os


print("> Generating twine strings for Android....")
src_file = os.path.dirname(os.path.realpath(__file__)) + "/../../core-ui/assets/twine-strings.txt"
target_dir = os.path.dirname(os.path.realpath(__file__)) + "/../../../android/core-ui/src/main/res"
gem_path = os.popen('gem env').read()
twine_path = "/twine"
dir_path = "- EXECUTABLE DIRECTORY: "

for item in gem_path.split("\n"):
    if dir_path in item:
        twine_path = item.strip().replace(dir_path,"") + twine_path

localization_cmd = twine_path + " generate-all-localization-files --format android " + src_file + " " + target_dir
os.system(localization_cmd)
print(" Twine string generation for Android - Completed")