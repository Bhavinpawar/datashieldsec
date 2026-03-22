const sections = document.querySelectorAll(".section");
let index = 0;

window.addEventListener("wheel", (e) => {
    if (e.deltaY > 0) {
        index = Math.min(index + 1, sections.length - 1);
    } else {
        index = Math.max(index - 1, 0);
    }

    sections[index].scrollIntoView({ behavior: "smooth" });
});